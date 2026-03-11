package football.information.modai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ModaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModaiApplication.class, args);
    }

}
