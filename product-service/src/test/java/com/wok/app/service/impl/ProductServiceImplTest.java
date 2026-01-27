package com.wok.app.service.impl;

import com.wok.app.domain.Product;
import com.wok.app.exception.wrapper.ProductNotFoundException;
import com.wok.app.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Service Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .productId(1)
                .productTitle("Test Product")
                .quantity(10)
                .priceUnit(99.99)
                .build();
    }

    @Test
    @DisplayName("Should reduce stock successfully when sufficient quantity")
    void reduceStock_Success() {
        // Arrange
        when(productRepository.findById(1)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        productService.reduceStock(1, 3);

        // Assert
        assertEquals(7, testProduct.getQuantity());
        verify(productRepository, times(1)).save(testProduct);
    }

    @Test
    @DisplayName("Should throw exception when insufficient stock")
    void reduceStock_InsufficientStock_ThrowsException() {
        // Arrange
        when(productRepository.findById(1)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> productService.reduceStock(1, 15));

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void reduceStock_ProductNotFound_ThrowsException() {
        // Arrange
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProductNotFoundException.class,
                () -> productService.reduceStock(999, 1));
    }

    @Test
    @DisplayName("Should reduce stock to exactly zero")
    void reduceStock_ToZero_Success() {
        // Arrange
        when(productRepository.findById(1)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        productService.reduceStock(1, 10);

        // Assert
        assertEquals(0, testProduct.getQuantity());
    }
}
