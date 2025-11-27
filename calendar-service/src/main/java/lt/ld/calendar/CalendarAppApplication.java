package lt.ld.calendar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CalendarAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalendarAppApplication.class, args);
    }
}
