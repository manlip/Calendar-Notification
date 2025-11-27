package lt.ld.calendar.holiday.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "holiday.api")
@Getter
@Setter
public class HolidayApiProperties {
    private String baseUrl;
    private String endpoint;
    private String countryCode;
}
