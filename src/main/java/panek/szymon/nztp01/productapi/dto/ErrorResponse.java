package panek.szymon.nztp01.productapi.dto;

import lombok.Value;

@Value
public class ErrorResponse {
    String field;
    String message;
    int status;
    String errorType;
}