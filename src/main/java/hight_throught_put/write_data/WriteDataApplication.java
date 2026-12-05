package hight_throught_put.write_data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WriteDataApplication {

	public static void main(String[] args) {
		SpringApplication.run(WriteDataApplication.class, args);
	}

}
