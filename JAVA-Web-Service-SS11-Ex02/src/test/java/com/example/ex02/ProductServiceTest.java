package com.example.ex02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductService.Product mockProduct;

    @BeforeEach
    void setUp() {
        // Giả lập một sản phẩm có sẵn trong kho với số lượng 50
        mockProduct = new ProductService.Product("PROD-01", 50);
    }

    // 1. Thêm số lượng hợp lệ vào sản phẩm hiện có (Happy Path)
    @Test
    void shouldAddStockSuccessfully() {
        // Arrange
        when(productRepository.findById("PROD-01")).thenReturn(Optional.of(mockProduct));

        // Act
        int newStock = productService.updateStock("PROD-01", 20);

        // Assert
        assertThat(newStock).isEqualTo(70);
        verify(productRepository, times(1)).save(mockProduct);
    }

    // 2. Trừ số lượng hợp lệ từ sản phẩm hiện có (Happy Path)
    @Test
    void shouldSubtractStockSuccessfully() {
        // Arrange
        when(productRepository.findById("PROD-01")).thenReturn(Optional.of(mockProduct));

        // Act
        int newStock = productService.updateStock("PROD-01", -15);

        // Assert
        assertThat(newStock).isEqualTo(35);
        verify(productRepository, times(1)).save(mockProduct);
    }

    // 3. Cố gắng trừ số lượng lớn hơn tồn kho hiện có (Unhappy Path)
    @Test
    void shouldThrowException_WhenSubtractingMoreThanAvailableStock() {
        // Arrange
        when(productRepository.findById("PROD-01")).thenReturn(Optional.of(mockProduct));

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock("PROD-01", -60))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        // Xác minh phương thức save KHÔNG BAO GIỜ được gọi vì tiến trình đã bị ném lỗi
        verify(productRepository, never()).save(any());
    }

    // 4. Cập nhật tồn kho cho sản phẩm không tồn tại (Unhappy Path)
    @Test
    void shouldThrowException_WhenProductNotFound() {
        // Arrange
        when(productRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock("INVALID-ID", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: INVALID-ID");

        // Xác minh phương thức save KHÔNG BAO GIỜ được gọi
        verify(productRepository, never()).save(any());
    }

    // 5. Kiểm tra xem phương thức save có được gọi đúng cách với giá trị chuẩn xác không
    @Test
    void shouldCallSaveMethodWithCorrectProductState() {
        // Arrange
        when(productRepository.findById("PROD-01")).thenReturn(Optional.of(mockProduct));

        // Act
        productService.updateStock("PROD-01", 25);

        // Assert
        // Sử dụng ArgumentCaptor để "chộp" lấy đối tượng được truyền vào hàm save()
        ArgumentCaptor<ProductService.Product> productCaptor = ArgumentCaptor.forClass(ProductService.Product.class);
        verify(productRepository).save(productCaptor.capture());

        ProductService.Product savedProduct = productCaptor.getValue();
        assertThat(savedProduct.getId()).isEqualTo("PROD-01");
        assertThat(savedProduct.getStockQuantity()).isEqualTo(75); // 50 + 25 = 75
    }
}