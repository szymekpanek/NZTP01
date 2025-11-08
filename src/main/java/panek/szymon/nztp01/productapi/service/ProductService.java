package panek.szymon.nztp01.productapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import panek.szymon.nztp01.productapi.dto.ProductCreateDto;
import panek.szymon.nztp01.productapi.dto.ProductResponseDto;
import panek.szymon.nztp01.productapi.exception.ProductValidationException;
import panek.szymon.nztp01.productapi.mapper.ProductMapper;
import panek.szymon.nztp01.productapi.model.Product;
import panek.szymon.nztp01.productapi.model.ProductCategory;
import panek.szymon.nztp01.productapi.model.ProductHistory;
import panek.szymon.nztp01.productapi.repository.ProductHistoryRepository;
import panek.szymon.nztp01.productapi.repository.ProductRepository;

import java.util.List;
import java.util.Locale;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductHistoryRepository productHistoryRepository;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper, ProductHistoryRepository productHistoryRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productHistoryRepository = productHistoryRepository;
    }


    public List<ProductResponseDto> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return productMapper.toResponseDtoList(products);
    }


    public List<ProductHistory> getAllHistory() {
        return productHistoryRepository.findAll();
    }

    public ProductResponseDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return productMapper.toResponseDto(product);
    }


    @Transactional
    public ProductResponseDto createProduct(ProductCreateDto dto) {
        if (productRepository.findByName(dto.getName()).isPresent()) {
            throw new ProductValidationException("name", "Product with this name already exists.");
        }

        validatePrice(dto.getCategory(), dto.getPrice());
        Product newProduct = productMapper.toEntity(dto);
        Product savedProduct = productRepository.save(newProduct);
        return productMapper.toResponseDto(savedProduct);
    }

    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductCreateDto dto) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        String oldName = existingProduct.getName();
        Double oldPrice = existingProduct.getPrice();
        Integer oldQuantity = existingProduct.getQuantity();

        if (dto.getName() != null && !oldName.equals(dto.getName())) {
            productRepository.findByName(dto.getName())
                    .filter(p -> !p.getId().equals(id))
                    .ifPresent(p -> {
                        throw new ProductValidationException("name", "Product with this name already exists.");
                    });
            logChange(existingProduct, "name", oldName, dto.getName());
            existingProduct.setName(dto.getName());
        }

        if (dto.getPrice() != null) {
            validatePrice(dto.getCategory(), dto.getPrice());
            if (Double.compare(oldPrice, dto.getPrice()) != 0) {
                logChange(existingProduct, "price",
                        String.format(Locale.US, "%.2f", oldPrice),
                        String.format(Locale.US, "%.2f", dto.getPrice()));
                existingProduct.setPrice(dto.getPrice());
            }
        }

        if (dto.getQuantity() != null && !oldQuantity.equals(dto.getQuantity())) {
            logChange(existingProduct, "quantity", oldQuantity.toString(), dto.getQuantity().toString());
            existingProduct.setQuantity(dto.getQuantity());
        }

        existingProduct.setCategory(dto.getCategory());

        Product updatedProduct = productRepository.save(existingProduct);
        return productMapper.toResponseDto(updatedProduct);
    }


    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    private void validatePrice(ProductCategory category, Double price) {
        double min = category.getMinPrice();
        double max = category.getMaxPrice();

        if (price < min || price > max) {

            throw new ProductValidationException("price",
                    String.format(Locale.US, "Price for category %s must be between %.2f PLN and %.2f PLN.", category.name(), min, max));
        }
    }


    private void logChange(Product product, String field, String oldVal, String newVal) {

        if (oldVal == null || !oldVal.equals(newVal)) {
            ProductHistory history = new ProductHistory(product, field, oldVal, newVal);
            System.out.println("Checkpoint");
            productHistoryRepository.save(history);
        }
    }
}