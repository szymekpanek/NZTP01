package panek.szymon.nztp01.productapi.dto;


import lombok.Value;
import panek.szymon.nztp01.productapi.model.ProductCategory;

@Value
public class ProductResponseDto {
    Long id;
    String name;
    Double price;
    Integer quantity;
    ProductCategory category;

}