package cl.hikeshop;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HikeShopApplication {

    public static void main(String[] args) {
        // La fecha de las boletas se registra en hora de Chile, aunque el servidor (EC2/Docker) use UTC
        TimeZone.setDefault(TimeZone.getTimeZone("America/Santiago"));
        SpringApplication.run(HikeShopApplication.class, args);
    }
}
