package panek.szymon.nztp01.productapi.mapper;

import panek.szymon.nztp01.productapi.dto.ProductCreateDto;
import panek.szymon.nztp01.productapi.dto.ProductResponseDto;
import panek.szymon.nztp01.productapi.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {
    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    ProductResponseDto toResponseDto(Product product);

    Product toEntity(ProductCreateDto productDto);

    List<ProductResponseDto> toResponseDtoList(List<Product> products);
}