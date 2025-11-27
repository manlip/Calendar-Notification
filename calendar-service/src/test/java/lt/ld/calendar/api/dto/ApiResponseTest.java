package lt.ld.calendar.api.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ApiResponseTest {

    @Test
    void successShouldPopulateAllFieldsCorrectly() {
        ApiResponse<String> response = ApiResponse.success("created", "payload");

        assertThat(response.timestamp()).isNotNull();
        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("created");
        assertThat(response.errorCode()).isNull();
        assertThat(response.data()).isEqualTo("payload");
    }

    @Test
    void failureShouldSetSuccessFalseAndNullData() {
        ApiResponse<Void> response = ApiResponse.failure("boom");

        assertThat(response.timestamp()).isNotNull();
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo("boom");
        assertThat(response.errorCode()).isNull();
        assertThat(response.data()).isNull();
    }

    @Test
    void failureWithErrorCodeShouldIncludeErrorCode() {
        ApiResponse<Void> response = ApiResponse.failure("Not found", "REMINDER_NOT_FOUND");

        assertThat(response.timestamp()).isNotNull();
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo("Not found");
        assertThat(response.errorCode()).isEqualTo("REMINDER_NOT_FOUND");
        assertThat(response.data()).isNull();
    }
}
