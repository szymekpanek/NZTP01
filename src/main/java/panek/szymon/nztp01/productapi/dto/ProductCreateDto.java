package panek.szymon.nztp01.productapi.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import panek.szymon.nztp01.productapi.model.ProductCategory;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductCreateDto {

    // Name validation
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 20, message = "Name must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9]*$", message = "Name can only contain letters and digits")
    private String name;

    // Price validation
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private Double price;

    // Quantity validation
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity must be at least 0")
    private Integer quantity;

    // Category validation
    @NotNull(message = "Category is required")
    private ProductCategory category;
}