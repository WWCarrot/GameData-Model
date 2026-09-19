package com.gameinsight.common.exception;

import com.gameinsight.common.api.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    @Test
    void shouldReturnBadGatewayForExternalServiceFailure() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<ApiResponse<Void>> response = handler.handleExternalService(
                new ExternalServiceException("DeepSeek API 暂时不可用，请稍后重试", null)
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).isEqualTo(new ApiResponse<>(
                HttpStatus.BAD_GATEWAY.value(),
                "DeepSeek API 暂时不可用，请稍后重试",
                null
        ));
    }
}
