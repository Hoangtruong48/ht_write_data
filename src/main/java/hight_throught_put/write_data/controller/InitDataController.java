package hight_throught_put.write_data.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import hight_throught_put.write_data.service.DataGenerateService;
import hight_throught_put.write_data.service.impl.WriteHoSoServiceImpl;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/init")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Log4j2
public class InitDataController {
    DataGenerateService dataGenerateService;
    WriteHoSoServiceImpl writeHoSoService;
    @PostMapping("/{number}")
    public ResponseEntity<?> initData(@PathVariable Integer number) {
        dataGenerateService.generateMillionRecords(number);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{numberFake}")
    public ResponseEntity<?> fakeData(@PathVariable Integer numberFake) throws JsonProcessingException {
        for (int i = 0; i < 5; i++) {
            writeHoSoService.createBatchFakeHoSo(numberFake);
        }
        return ResponseEntity.ok().build();
    }
}
