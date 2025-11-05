package panek.szymon.nztp01.productapi.exception;

import lombok.Getter;

@Getter
public class ProductValidationException extends RuntimeException {

    private final String fieldName;
    public ProductValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

}