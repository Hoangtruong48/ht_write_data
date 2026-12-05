package hight_throught_put.write_data.repo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qlsc.qlsc_common.constant.KafkaConstant;
import com.qlsc.qlsc_common.enums.SyncDataType;
import com.qlsc.qlsc_common.message.SyncHoSoMessage;
import hight_throught_put.write_data.HoSoRequest;
import hight_throught_put.write_data.entity.Diem;
import hight_throught_put.write_data.entity.HoSo;
import hight_throught_put.write_data.entity.NguyenVong;
import hight_throught_put.write_data.entity.OutBoxEvent;
import hight_throught_put.write_data.enums.OutboxStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HoSoSyncDataRepository {
    HoSoRepository hoSoRepository;
    DiemRepository diemRepository;
    NguyenVongRepository nguyenVongRepository;
    ObjectMapper objectMapper;
    OutboxEventRepository outboxEventRepository;

    @Transactional(rollbackFor = Exception.class)
    public void upsertHoSoAndPublishKafka(HoSo hoSo, HoSoRequest hoSoRequest, SyncDataType type) throws JsonProcessingException {
        hoSoRepository.saveAndFlush(hoSo);
        diemRepository.deleteAllByMaHoSo(hoSo.getMaHoSo());
        nguyenVongRepository.deleteAllByMaHoSo(hoSo.getMaHoSo());
        List<Diem> diems = new ArrayList<>();
        List<NguyenVong> nguyenVongs = new ArrayList<>();
        if (hoSoRequest != null) {
            diems = convertDiemFromRequest(hoSoRequest, hoSo.getMaHoSo());
            nguyenVongs = convertNguyenVongFromRequest(hoSoRequest, hoSo.getMaHoSo());
            diemRepository.saveAll(diems);
            nguyenVongRepository.saveAll(nguyenVongs);
        }

        Map<String, Object> docHoSo = flattenHoSo(hoSo, diems, nguyenVongs);
        SyncHoSoMessage syncMessage = SyncHoSoMessage.builder()
                .syncDataType(type)
                .maHoSo(hoSo.getMaHoSo())
                .fieldChanges(docHoSo)
                .build();
        OutBoxEvent outBoxEvent = OutBoxEvent.builder()
                .topic(KafkaConstant.TOPIC_SYNC_DATA)
                .aggregateId(null)
                .payload(objectMapper.writeValueAsString(syncMessage))
                .status(OutboxStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        outboxEventRepository.save(outBoxEvent);
    }

    private Map<String, Object> flattenHoSo(HoSo hoSo, List<Diem> diems, List<NguyenVong> nguyenVongs) {
        Map<String, Object> map = objectMapper.convertValue(hoSo, new TypeReference<>() {
        });
        if (!diems.isEmpty()) {
            List<HoSoRequest.DiemThi> diemThi = diems.stream()
                    .map(d -> {
                HoSoRequest.DiemThi dto = new HoSoRequest.DiemThi();
                BeanUtils.copyProperties(d, dto);
                return dto;
            }).toList();
            map.put("diemThis", diemThi);
        }

        if (!nguyenVongs.isEmpty()) {
            List<HoSoRequest.NguyenVongHs> nguyenVongHs = nguyenVongs.stream()
                    .map(nv -> {
                HoSoRequest.NguyenVongHs dto = new HoSoRequest.NguyenVongHs();
                BeanUtils.copyProperties(nv, dto);
                return dto;
            }).toList();
            map.put("nguyenVongs", nguyenVongHs);
        }
        return map;

    }

    /**
     * HÀM MỚI THÊM: Lưu Batch cho cả 4 bảng (HoSo, Diem, NguyenVong, OutBoxEvent)
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchInsertHoSoAndOutbox(List<HoSo> hoSoList, List<HoSoRequest> requestList) throws JsonProcessingException {
        if (hoSoList == null || hoSoList.isEmpty()) return;

        // 1. Lưu batch toàn bộ HoSo (Hibernate tự sinh UUID cho maHoSo ngay trong bộ nhớ)
        List<HoSo> savedHoSos = hoSoRepository.saveAll(hoSoList);

        List<Diem> allDiems = new ArrayList<>(savedHoSos.size() * 3);
        List<NguyenVong> allNguyenVongs = new ArrayList<>(savedHoSos.size() * 2);
        List<OutBoxEvent> allOutboxEvents = new ArrayList<>(savedHoSos.size());
        LocalDateTime now = LocalDateTime.now();

        // 2. Gom toàn bộ Diem, NguyenVong và OutBoxEvent của cả lô vào 3 List lớn
        for (int i = 0; i < savedHoSos.size(); i++) {
            HoSo savedHoSo = savedHoSos.get(i);
            HoSoRequest req = requestList.get(i);
            String maHoSo = savedHoSo.getMaHoSo();

            List<Diem> diems = convertDiemFromRequest(req, maHoSo);
            List<NguyenVong> nguyenVongs = convertNguyenVongFromRequest(req, maHoSo);

            allDiems.addAll(diems);
            allNguyenVongs.addAll(nguyenVongs);

            Map<String, Object> docHoSo = flattenHoSo(savedHoSo, diems, nguyenVongs);
            SyncHoSoMessage syncMessage = SyncHoSoMessage.builder()
                    .syncDataType(SyncDataType.CREATE)
                    .maHoSo(maHoSo)
                    .fieldChanges(docHoSo)
                    .build();

            OutBoxEvent outBoxEvent = OutBoxEvent.builder()
                    .topic(KafkaConstant.TOPIC_SYNC_DATA)
                    .aggregateId(null)
                    .payload(objectMapper.writeValueAsString(syncMessage))
                    .status(OutboxStatus.PENDING)
                    .createdAt(now)
                    .build();

            allOutboxEvents.add(outBoxEvent);
        }

        // 3. Gọi saveAll một lần duy nhất cho từng bảng con và bảng Outbox
        diemRepository.saveAll(allDiems);
        nguyenVongRepository.saveAll(allNguyenVongs);
        outboxEventRepository.saveAll(allOutboxEvents);
    }

    private List<NguyenVong> convertNguyenVongFromRequest(HoSoRequest hoSoRequest, String maHoSo) {
        List<HoSoRequest.NguyenVongHs> nvs = hoSoRequest.getNguyenVongs();
        return nvs.stream().map(nv -> {
            NguyenVong nguyenVong = new NguyenVong();
            BeanUtils.copyProperties(nv, nguyenVong);
            nguyenVong.setMaHoSo(maHoSo);
            return nguyenVong;
        }).toList();
    }

    private List<Diem> convertDiemFromRequest(HoSoRequest hoSoRequest, String maHoSo) {
        List<HoSoRequest.DiemThi> diems = hoSoRequest.getDiemThis();
        return diems.stream().map(d -> {
            Diem diem = new Diem();
            BeanUtils.copyProperties(d, diem);
            diem.setMaHoSo(maHoSo);
            return diem;
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteHoSoAndSendKafka(String maHoSoId) throws JsonProcessingException {
        hoSoRepository.deleteById(maHoSoId);
        diemRepository.deleteAllByMaHoSo(maHoSoId);
        nguyenVongRepository.deleteAllByMaHoSo(maHoSoId);
        SyncHoSoMessage syncMessage = SyncHoSoMessage.builder()
                .syncDataType(SyncDataType.DELETE)
                .maHoSo(maHoSoId)
                .fieldChanges(null)
                .build();
        OutBoxEvent outBoxEvent = OutBoxEvent.builder()
                .topic(KafkaConstant.TOPIC_SYNC_DATA)
                .aggregateId(null)
                .payload(objectMapper.writeValueAsString(syncMessage))
                .status(OutboxStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        outboxEventRepository.save(outBoxEvent);
    }
}
