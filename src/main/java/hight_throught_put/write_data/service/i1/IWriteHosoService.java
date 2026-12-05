package hight_throught_put.write_data.service.i1;

import com.fasterxml.jackson.core.JsonProcessingException;
import hight_throught_put.write_data.HoSoRequest;
import hight_throught_put.write_data.response.HoSoResponse;

import java.sql.ConnectionBuilder;

public interface IWriteHosoService {
    HoSoResponse getHoSoById(String maHoSoId);

    HoSoResponse createHoSo(HoSoRequest hoSoRequest)  throws JsonProcessingException;

    HoSoResponse updateHoSo(String maHoSoId, HoSoRequest hoSoRequest) throws JsonProcessingException;

    void deleteHoSo(String maHoSoId) throws JsonProcessingException;

    void createBatchFakeHoSo(int n) throws JsonProcessingException;
}
