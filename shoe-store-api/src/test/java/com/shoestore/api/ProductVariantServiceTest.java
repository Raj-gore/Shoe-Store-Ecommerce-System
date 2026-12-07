
package com.shoestore.api;
import com.shoestore.api.exception.ResourceNotFoundException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.shoestore.api.model.Product;
import com.shoestore.api.model.ProductVariant;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.repository.ProductVariantRepository;
import com.shoestore.api.service.ProductVariantService;
import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.exception.ProductNotFoundException;
import com.shoestore.api.repository.OrderItemRepository;

@ExtendWith(MockitoExtension.class)
class ProductVariantServiceTest {

    @Mock
    private ProductVariantRepository variantRepository;

    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private OrderItemRepository orderItemRepository;
    
    @InjectMocks
    private ProductVariantService variantService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
    }

    @Test
    void addVariant_shouldThrowException_whenProductIdIsInvalid() {

        ProductVariant variant = new ProductVariant();

        assertThrows(BadRequestException.class,
                () -> variantService.addVariant(0, variant));

        verifyNoInteractions(productRepository, variantRepository);
    }

    @Test
    void addVariant_shouldThrowException_whenVariantIsNull() {

        assertThrows(BadRequestException.class,
                () -> variantService.addVariant(2, null));

        verifyNoInteractions(productRepository, variantRepository);
    }

    @Test
    void addVariant_shouldThrowException_whenProductDoesNotExist() {

        when(productRepository.findById(999))
                .thenReturn(Optional.empty());

        ProductVariant variant = new ProductVariant();

        assertThrows(ProductNotFoundException.class,
                () -> variantService.addVariant(999, variant));
    }

@Test
void addVariant_shouldThrowException_whenShoeSizeIsInvalid() {

    when(productRepository.findById(2))
            .thenReturn(Optional.of(product));

    ProductVariant variant = new ProductVariant();
    variant.setSize(0);
    variant.setStockQuantity(5);

    assertThrows(BadRequestException.class,
            () -> variantService.addVariant(2, variant));

    verify(variantRepository, never()).save(any());
}

@Test
void addVariant_shouldThrowException_whenStockIsNegative() {

    when(productRepository.findById(2))
            .thenReturn(Optional.of(product));

    ProductVariant variant = new ProductVariant();
    variant.setSize(12);
    variant.setStockQuantity(-5);

    assertThrows(BadRequestException.class,
            () -> variantService.addVariant(2, variant));

    verify(variantRepository, never()).save(any());
}

@Test
void addVariant_shouldThrowException_whenSizeAlreadyExists() {

    when(productRepository.findById(2))
            .thenReturn(Optional.of(product));

    when(variantRepository.existsByProduct_IdAndSize(2, 10))
            .thenReturn(true);

    ProductVariant variant = new ProductVariant();
    variant.setSize(10);
    variant.setStockQuantity(5);

    assertThrows(BadRequestException.class,
            () -> variantService.addVariant(2, variant));

    verify(variantRepository, never()).save(any());
}

@Test
void addVariant_shouldSaveVariant_whenDataIsValid() {

    when(productRepository.findById(2))
            .thenReturn(Optional.of(product));

    when(variantRepository.existsByProduct_IdAndSize(2, 12))
            .thenReturn(false);

    when(variantRepository.save(any(ProductVariant.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    ProductVariant variant = new ProductVariant();
    variant.setSize(12);
    variant.setStockQuantity(5);

    ProductVariant savedVariant =
            variantService.addVariant(2, variant);

    assertNotNull(savedVariant);
    assertEquals(12, savedVariant.getSize());
    assertEquals(5, savedVariant.getStockQuantity());
    assertSame(product, savedVariant.getProduct());

    verify(variantRepository, times(1)).save(variant);
}


@Test
void deleteVariant_shouldDeleteVariant_whenVariantExists() {

    ProductVariant variant = new ProductVariant();

    when(variantRepository.findById(6))
            .thenReturn(Optional.of(variant));

    assertDoesNotThrow(() -> variantService.deleteVariant(6));

    verify(variantRepository, times(1)).delete(variant);
}

@Test
void deleteVariant_shouldThrowException_whenVariantIdIsInvalid() {

    assertThrows(BadRequestException.class,
            () -> variantService.deleteVariant(0));

    verifyNoInteractions(variantRepository);
}

@Test
void deleteVariant_shouldThrowException_whenVariantDoesNotExist() {

    when(variantRepository.findById(999))
            .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class,
            () -> variantService.deleteVariant(999));

    verify(variantRepository, never()).delete(any());
}

@Test
void getAllVariants_shouldReturnAllVariants() {

    List<ProductVariant> variants = List.of(
            new ProductVariant(),
            new ProductVariant()
    );

    when(variantRepository.findAll()).thenReturn(variants);

    List<ProductVariant> result = variantService.getAllVariants();

    assertEquals(2, result.size());
    verify(variantRepository, times(1)).findAll();
}

@Test
void getVariantsByProductId_shouldReturnVariants_whenProductExists() {

    when(productRepository.existsById(2)).thenReturn(true);

    List<ProductVariant> variants = List.of(
            new ProductVariant(),
            new ProductVariant()
    );

    when(variantRepository.findByProduct_Id(2))
            .thenReturn(variants);

    List<ProductVariant> result =
            variantService.getVariantsByProductId(2);

    assertEquals(2, result.size());
    verify(variantRepository, times(1)).findByProduct_Id(2);
}

@Test
void getVariantsByProductId_shouldThrowException_whenProductDoesNotExist() {

    when(productRepository.existsById(999)).thenReturn(false);

    assertThrows(ProductNotFoundException.class,
            () -> variantService.getVariantsByProductId(999));

    verify(variantRepository, never()).findByProduct_Id(anyInt());
}

@Test
void addVariant_shouldRejectNegativeProductId() {

    ProductVariant variant = new ProductVariant();

    assertThrows(BadRequestException.class,
            () -> variantService.addVariant(-1, variant));

    verifyNoInteractions(productRepository, variantRepository);
}

@Test
void addVariant_shouldAcceptMaximumShoeSize() {

    when(productRepository.findById(2))
            .thenReturn(Optional.of(product));

    when(variantRepository.existsByProduct_IdAndSize(2, 20))
            .thenReturn(false);

    when(variantRepository.save(any(ProductVariant.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    ProductVariant variant = new ProductVariant();
    variant.setSize(20);
    variant.setStockQuantity(5);

    ProductVariant result = variantService.addVariant(2, variant);

    assertEquals(20, result.getSize());
    verify(variantRepository).save(variant);
}

@Test
void addVariant_shouldRejectShoeSizeAboveMaximum() {

    when(productRepository.findById(2))
            .thenReturn(Optional.of(product));

    ProductVariant variant = new ProductVariant();
    variant.setSize(21);
    variant.setStockQuantity(5);

    assertThrows(BadRequestException.class,
            () -> variantService.addVariant(2, variant));

    verify(variantRepository, never()).save(any());
}

@Test
void getAllVariants_shouldReturnEmptyList_whenNoVariantsExist() {

    when(variantRepository.findAll()).thenReturn(List.of());

    List<ProductVariant> result = variantService.getAllVariants();

    assertTrue(result.isEmpty());
}

}
