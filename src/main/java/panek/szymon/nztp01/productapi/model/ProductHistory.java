package panek.szymon.nztp01.productapi.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@Table(name = "product_history")
public class ProductHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private Product product;

    @Transient
    private Long productId;



    @Column(nullable = false)
    private LocalDateTime changeDate = LocalDateTime.now();

    @Column(nullable = false)
    private String fieldName;

    private String oldValue;

    private String newValue;

    public ProductHistory(Product product, String fieldName, String oldValue, String newValue) {
        this.product = product;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }
}