package panek.szymon.nztp01.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import panek.szymon.nztp01.productapi.dto.ProductCreateDto;
import panek.szymon.nztp01.productapi.dto.ProductResponseDto;
import panek.szymon.nztp01.productapi.exception.ProductValidationException;
import panek.szymon.nztp01.productapi.mapper.ProductMapper;
import panek.szymon.nztp01.productapi.model.Product;
import panek.szymon.nztp01.productapi.model.ProductCategory;
import panek.szymon.nztp01.productapi.model.ProductHistory;
import panek.szymon.nztp01.productapi.repository.ProductHistoryRepository;
import panek.szymon.nztp01.productapi.repository.ProductRepository;
import panek.szymon.nztp01.productapi.service.ProductService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductHistoryRepository productHistoryRepository;


    private ProductCreateDto validDto;
    private Product savedProduct;
    private ProductResponseDto expectedDto;

    @BeforeEach
    void setUp() {
        // 1. DANE STARTOWE
        validDto = new ProductCreateDto("LaptopX", 5000.0, 10, ProductCategory.ELECTRONICS);

        savedProduct = new Product(1L, "LaptopX", 5000.0, 10, ProductCategory.ELECTRONICS);
        expectedDto = new ProductResponseDto(1L, "LaptopX", 5000.0, 10, ProductCategory.ELECTRONICS);

        // 2. STUBBINGS UŻYWANE W WIELU TESTACH (Użycie lenient() by uniknąć UnnecessaryStubbing)

        // Domyślne założenie: nazwa jest unikalna
        lenient().when(productRepository.findByName(anyString())).thenReturn(Optional.empty());

        // Konfiguracja do ścieżki sukcesu
        lenient().when(productRepository.save(any(Product.class))).thenReturn(savedProduct);
        lenient().when(productMapper.toEntity(any(ProductCreateDto.class))).thenReturn(savedProduct);
        lenient().when(productMapper.toResponseDto(any(Product.class))).thenReturn(expectedDto);
    }

    // --- TESTY CREATE (Pomyślne) ---

    @Test
    void createProduct_Success() {
        ProductResponseDto result = productService.createProduct(validDto);

        verify(productRepository, times(1)).findByName(validDto.getName());
        verify(productRepository, times(1)).save(any(Product.class));
        verify(productMapper, times(1)).toEntity(validDto);

        assertNotNull(result);
        assertEquals(expectedDto.getName(), result.getName());
        assertEquals(ProductCategory.ELECTRONICS, result.getCategory());
    }

    // --- TESTY WALIDACJI BIZNESOWEJ (Wymagane) ---

    @Test
    void createProduct_ThrowsException_IfNameNotUnique() {
        // Przygotowanie: symulacja, że produkt o tej nazwie już istnieje
        when(productRepository.findByName(validDto.getName())).thenReturn(Optional.of(savedProduct));

        // Sprawdzenie, czy rzucony zostanie wyjątek ProductValidationException
        ProductValidationException exception = assertThrows(ProductValidationException.class, () -> productService.createProduct(validDto));

        // Weryfikacja komunikatu i pola błędu
        assertEquals("name", exception.getFieldName());
        assertEquals("Product with this name already exists.", exception.getMessage()); // Używamy dokładnego komunikatu

        // Weryfikacja, czy zapis nie nastąpił
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_ThrowsException_IfPriceTooLow() {
        // Przygotowanie: cena poniżej min (50.0) dla ELECTRONICS
        validDto.setPrice(49.99);
        validDto.setCategory(ProductCategory.ELECTRONICS);

        // Sprawdzenie, czy rzucony zostanie wyjątek
        ProductValidationException exception = assertThrows(ProductValidationException.class, () -> productService.createProduct(validDto));

        // Weryfikacja komunikatu i pola błędu (Sprawdzamy kluczowe frazy, by być stabilnym)
        assertEquals("price", exception.getFieldName());
        assertTrue(exception.getMessage().contains("ELECTRONICS"));
        assertTrue(exception.getMessage().contains("50.00"));

        // Weryfikacja, czy zapis nie nastąpił
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_ThrowsException_IfPriceTooHigh() {
        // Przygotowanie: cena powyżej max (500.0) dla BOOKS
        validDto.setPrice(500.01);
        validDto.setCategory(ProductCategory.BOOKS);

        // Sprawdzenie, czy rzucony zostanie wyjątek
        ProductValidationException exception = assertThrows(ProductValidationException.class, () -> productService.createProduct(validDto));

        // Weryfikacja komunikatu i pola błędu
        assertEquals("price", exception.getFieldName());
        assertTrue(exception.getMessage().contains("BOOKS"));
        assertTrue(exception.getMessage().contains("500.00"));

        // Weryfikacja, czy zapis nie nastąpił
        verify(productRepository, never()).save(any());
    }

    // --- TESTY READ ---

    @Test
    void getProductById_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(savedProduct));

        ProductResponseDto result = productService.getProductById(1L);

        // Weryfikacja, czy mapowanie nastąpiło
        verify(productMapper, times(1)).toResponseDto(savedProduct);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getProductById_ThrowsException_NotFound() {
        when(productRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Sprawdzenie, czy rzucony zostanie wyjątek RuntimeException (używany dla 404)
        assertThrows(RuntimeException.class, () -> productService.getProductById(99L));
    }

    // --- TESTY DELETE (Prosta weryfikacja) ---

    @Test
    void deleteProduct_Success() {
        // Przygotowanie: produkt istnieje
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        // Weryfikacja, czy metoda deleteById została wywołana
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProduct_ThrowsException_NotFound() {
        // Przygotowanie: produkt nie istnieje
        when(productRepository.existsById(99L)).thenReturn(false);

        // Sprawdzenie, czy rzucony zostanie wyjątek RuntimeException
        assertThrows(RuntimeException.class, () -> productService.deleteProduct(99L));

        // Weryfikacja, czy deleteById NIE zostało wywołane
        verify(productRepository, never()).deleteById(anyLong());
    }

    // ... Tutaj należałoby dodać testy dla updateProduct, w tym walidację unikalności nazwy przy edycji i logowania historii zmian.

    @Test
    void updateProduct_Success_LogsPriceAndQuantityChange() {
        // 1. PRZYGOTOWANIE
        // Utwórz istniejący produkt z początkowymi wartościami
        Product initialProduct = new Product(1L, "LaptopX", 5000.0, 10, ProductCategory.ELECTRONICS);
        ProductCreateDto updatedDto = new ProductCreateDto("LaptopY", 5500.0, 5, ProductCategory.ELECTRONICS); // Zmieniona nazwa, cena, ilość

        // 2. STUBBINGS
        // Krok 1: Produkt istnieje
        when(productRepository.findById(1L)).thenReturn(Optional.of(initialProduct));
        // Krok 2: Nazwa jest unikalna
        when(productRepository.findByName(updatedDto.getName())).thenReturn(Optional.empty());
        // Krok 3: Po zapisie zwraca się ten sam obiekt, ale z nowymi danymi
        when(productRepository.save(any(Product.class))).thenReturn(initialProduct);

        // 3. WYWOŁANIE
        productService.updateProduct(1L, updatedDto);

        // 4. WERYFIKACJA LOGOWANIA HISTORII (NAJWAŻNIEJSZE)

        // Zmieniono 3 pola: nazwa, cena, ilość. Sprawdzamy 3 wywołania logChange -> productHistoryRepository.save()
        verify(productHistoryRepository, times(3)).save(any(ProductHistory.class));

        // Weryfikacja zmiany CENY
        verify(productHistoryRepository).save(argThat(history ->
                history.getFieldName().equals("price") &&
                        history.getOldValue().equals("5000.0") &&
                        history.getNewValue().equals("5500.0")
        ));

        // Weryfikacja zmiany ILOŚCI
        verify(productHistoryRepository).save(argThat(history ->
                history.getFieldName().equals("quantity") &&
                        history.getOldValue().equals("10") &&
                        history.getNewValue().equals("5")
        ));

        // Weryfikacja zmiany NAZWY
        verify(productHistoryRepository).save(argThat(history ->
                history.getFieldName().equals("name") &&
                        history.getOldValue().equals("LaptopX") &&
                        history.getNewValue().equals("LaptopY")
        ));

        // Weryfikacja, czy zapis produktu i mapowanie nastąpiło
        verify(productRepository, times(1)).save(initialProduct);
    }

    @Test
    void updateProduct_Success_NoHistoryLoggedWhenValueIsSame() {
        // 1. PRZYGOTOWANIE

        Product initialProduct = new Product(1L, "LaptopX", 5000.0, 10, ProductCategory.ELECTRONICS);
        ProductCreateDto updatedDto = new ProductCreateDto("LaptopY", 5000.0, 10, ProductCategory.ELECTRONICS);

        // 2. STUBBINGS
        when(productRepository.findById(1L)).thenReturn(Optional.of(initialProduct));
        when(productRepository.findByName(updatedDto.getName())).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(initialProduct);

        // 3. WYWOŁANIE
        productService.updateProduct(1L, updatedDto);

        // 4. WERYFIKACJA LOGOWANIA HISTORII

        // Zmieniono tylko nazwę (LaptopX -> LaptopY). Oczekujemy 1 zapisu w historii.
        verify(productHistoryRepository, times(1)).save(any(ProductHistory.class));


        verify(productHistoryRepository).save(argThat(history ->
                history.getFieldName().equals("name")
        ));

        verify(productHistoryRepository, never()).save(argThat(history ->
                history.getFieldName().equals("price") || history.getFieldName().equals("quantity")
        ));
    }
}