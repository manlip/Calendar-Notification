package lt.ld.calendar.api;

import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import lt.ld.calendar.holiday.dto.NagerHolidayDto;
import lt.ld.calendar.holiday.infrastructure.config.HolidayApiProperties;
import lt.ld.calendar.holiday.infrastructure.gateway.NagerHolidayGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(properties = "spring.main.allow-bean-definition-overriding=true")
@AutoConfigureMockMvc
@SuppressWarnings("null")
class HolidayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HolidayApiProperties properties;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NagerHolidayGateway holidayGateway;

    private String expectedUrl;

    @BeforeEach
    void setUp() {
        Cache cache = cacheManager.getCache("holidays");
        if (cache != null) {
            cache.clear();
        }
        holidayGateway.clearCache();
        reset(restTemplate);
        expectedUrl = String.format("%s/%s/%s",
                properties.getBaseUrl(),
                properties.getEndpoint(),
                properties.getCountryCode());
    }

    @Test
    void shouldReturnHolidayDataFromExternalApi() throws Exception {
        LocalDate holidayDate = LocalDate.now().plusDays(3);
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class))
                .thenReturn(new NagerHolidayDto[]{
                        new NagerHolidayDto(holidayDate, "Mock Holiday", "Mock Holiday", properties.getCountryCode())
                });

        mockMvc.perform(get("/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].date").value(holidayDate.toString()))
                .andExpect(jsonPath("$.data[0].localName").value("Mock Holiday"));

        verify(restTemplate, times(1)).getForObject(expectedUrl, NagerHolidayDto[].class);
    }

    @Test
    void shouldGracefullyHandleExternalApiFailures() throws Exception {
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class))
                .thenThrow(new RestClientException("API down"));

        mockMvc.perform(get("/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void shouldCacheHolidayResponses() throws Exception {
        LocalDate holidayDate = LocalDate.now().plusDays(5);
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class))
                .thenReturn(new NagerHolidayDto[]{
                        new NagerHolidayDto(holidayDate, "Cached Holiday", "Cached Holiday", properties.getCountryCode())
                });

        mockMvc.perform(get("/holidays"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/holidays"))
                .andExpect(status().isOk());

        verify(restTemplate, times(1)).getForObject(expectedUrl, NagerHolidayDto[].class);
    }
        @TestConfiguration
        static class RestTemplateMockConfig {

                @Bean
                @Primary
                RestTemplate restTemplate() {
                        return Mockito.mock(RestTemplate.class);
                }
        }
}
