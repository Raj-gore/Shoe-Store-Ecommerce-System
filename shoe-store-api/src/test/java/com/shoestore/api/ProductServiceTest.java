
package com.shoestore.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.shoestore.api.exception.ProductNotFoundException;
import com.shoestore.api.service.ProductService;
import com.shoestore.api.model.Product;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.exception.ProductNotFoundException;
import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.model.ProductVariant;
import com.shoestore.api.repository.OrderItemRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setName("Air Max");
        product.setBrand("Nike");
        product.setPrice(new BigDecimal("5999.00"));

        ProductVariant variant = new ProductVariant();
        variant.setSize(8);
        variant.setStockQuantity(10);

        product.getVariants().add(variant);
    }
    @Test
    void addProduct_shouldSaveProduct_whenDataIsValid() {

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.addProduct(product);

        assertNotNull(result);
        assertEquals("Air Max", result.getName());
        assertEquals("Nike", result.getBrand());
        assertEquals(new BigDecimal("5999.00"), result.getPrice());

        verify(productRepository, times(1)).save(product);
    }

    @Test
    void addProduct_shouldThrowException_whenProductIsNull() {

        assertThrows(BadRequestException.class,
                () -> productService.addProduct(null));

        verify(productRepository, never()).save(any());
    }

    @Test
    void addProduct_shouldThrowException_whenNameIsEmpty() {

        product.setName(" ");

        assertThrows(BadRequestException.class,
                () -> productService.addProduct(product));

        verify(productRepository, never()).save(any());
    }

    @Test
    void addProduct_shouldThrowException_whenBrandIsEmpty() {

        product.setBrand("");

        assertThrows(BadRequestException.class,
                () -> productService.addProduct(product));

        verify(productRepository, never()).save(any());
    }

    @Test
    void addProduct_shouldThrowException_whenPriceIsZero() {

        product.setPrice(BigDecimal.ZERO);

        assertThrows(BadRequestException.class,
                () -> productService.addProduct(product));

        verify(productRepository, never()).save(any());
    }

    @Test
    void addProduct_shouldThrowException_whenPriceIsNegative() {

        product.setPrice(new BigDecimal("-100"));

        assertThrows(BadRequestException.class,
                () -> productService.addProduct(product));

        verify(productRepository, never()).save(any());
    }
    @Test
    void getAllProducts_shouldReturnProductList() {

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("Air Max", result.get(0).getName());

        verify(productRepository, times(1)).findAll();
    }

    @Test
    void getAllProducts_shouldReturnEmptyList() {

        when(productRepository.findAll())
                .thenReturn(List.of());

        List<Product> result = productService.getAllProducts();

        assertTrue(result.isEmpty());
    }

    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(1);

        assertTrue(result.isPresent());
        assertEquals("Air Max", result.get().getName());
    }

    @Test
    void getProductById_shouldReturnEmpty_whenProductDoesNotExist() {

        when(productRepository.findById(999))
                .thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(999);

        assertTrue(result.isEmpty());
    }

@Test
void updateProduct_shouldUpdateProduct_whenProductExists() {

    Product updatedProduct = new Product();
    updatedProduct.setName("Air Max Updated");
    updatedProduct.setBrand("Nike");
    updatedProduct.setPrice(new BigDecimal("6999.00"));

    when(productRepository.findById(1))
            .thenReturn(Optional.of(product));

    when(productRepository.save(any(Product.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    Product result = productService.updateProduct(1, updatedProduct);

    assertEquals("Air Max Updated", result.getName());
    assertEquals("Nike", result.getBrand());
    assertEquals(new BigDecimal("6999.00"), result.getPrice());

    verify(productRepository, times(1)).save(product);
}

@Test
void updateProduct_shouldThrowException_whenProductDoesNotExist() {

    when(productRepository.findById(999))
            .thenReturn(Optional.empty());

    assertThrows(ProductNotFoundException.class,
            () -> productService.updateProduct(999, product));

    verify(productRepository, never()).save(any());
}

@Test
void updateProduct_shouldThrowException_whenUpdatedProductIsInvalid() {

    product.setPrice(BigDecimal.ZERO);

    when(productRepository.findById(1))
            .thenReturn(Optional.of(new Product()));

    assertThrows(BadRequestException.class,
            () -> productService.updateProduct(1, product));

    verify(productRepository, never()).save(any());
}
@Test
void deleteProduct_shouldDeleteProduct_whenProductExists() {

    when(productRepository.findById(1))
            .thenReturn(Optional.of(product));

    productService.deleteProduct(1);

    verify(productRepository, times(1)).delete(product);
}

@Test
void deleteProduct_shouldThrowException_whenProductDoesNotExist() {

    when(productRepository.findById(999))
            .thenReturn(Optional.empty());

    assertThrows(ProductNotFoundException.class,
            () -> productService.deleteProduct(999));

    verify(productRepository, never()).delete(any());
}
@Test
void getProductById_shouldThrowException_whenIdIsInvalid() {
    assertThrows(BadRequestException.class,
            () -> productService.getProductById(0));
}

@Test
void updateProduct_shouldThrowException_whenIdIsInvalid() {
    assertThrows(BadRequestException.class,
            () -> productService.updateProduct(0, product));

    verify(productRepository, never()).findById(anyInt());
}

@Test
void deleteProduct_shouldThrowException_whenIdIsInvalid() {
    assertThrows(BadRequestException.class,
            () -> productService.deleteProduct(0));

    verify(productRepository, never()).findById(anyInt());
}
}
