package hight_throught_put.write_data.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import hight_throught_put.write_data.HoSoRequest;
import hight_throught_put.write_data.service.i1.IWriteHosoService;
import hight_throught_put.write_data.service.impl.WriteHoSoServiceImpl;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/hoso")
@RestController
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Log4j2
public class HoSoController {

    IWriteHosoService writeHosoService;

    @GetMapping("/{maHoSoId}")
    public ResponseEntity<?> getHoSoById(@PathVariable String maHoSoId) {
        return ResponseEntity.ok().body(writeHosoService.getHoSoById(maHoSoId));
    }

    @PostMapping("")
    public ResponseEntity<?> createHoSo(@RequestBody HoSoRequest hoSoRequest) throws JsonProcessingException {
        return ResponseEntity.ok().body(writeHosoService.createHoSo(hoSoRequest));
    }

    @PutMapping("/{maHoSoId}")
    public ResponseEntity<?> updateHoSo(@PathVariable String maHoSoId,
                                        @RequestBody HoSoRequest hoSoRequest) throws JsonProcessingException {
        return ResponseEntity.ok().body(writeHosoService.updateHoSo(maHoSoId, hoSoRequest));
    }

    @DeleteMapping("/{maHoSoId}")
    public ResponseEntity<?> deleteHoSo(@PathVariable String maHoSoId) throws JsonProcessingException {
        writeHosoService.deleteHoSo(maHoSoId);
        return ResponseEntity.noContent().build();
    }
}
