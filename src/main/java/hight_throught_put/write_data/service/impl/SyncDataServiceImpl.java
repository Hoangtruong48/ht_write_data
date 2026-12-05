package hight_throught_put.write_data.service.impl;

import hight_throught_put.write_data.service.i1.SyncDataService;
import org.springframework.stereotype.Service;

@Service
public class SyncDataServiceImpl implements SyncDataService {
    @Override
    public boolean syncOneHoSo(String maHoSo) {
        return true;
    }
}
