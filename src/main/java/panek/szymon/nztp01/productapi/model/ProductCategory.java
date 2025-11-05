package panek.szymon.nztp01.productapi.model;

import lombok.Getter;

@Getter
public enum ProductCategory {
    ELECTRONICS(50.0, 50000.0),
    BOOKS(5.0, 500.0),
    CLOTHING(10.0, 5000.0);

    private final double minPrice;
    private final double maxPrice;

    ProductCategory(double minPrice, double maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }
}