package org.yearup.service;

import org.yearup.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.Mockito.mock;

import org.yearup.models.Product;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;


public class ProductServiceTest
{
    //declares the repository and service needed for tests
    private ProductRepository productRepository;
    private ProductService productService;

    //runs before every test so each test starts fresh
    @BeforeEach
    public void setUp()
    {
        //creates a mock repository so we can test without a database
        productRepository = mock(ProductRepository.class);

        //creates a real service, give it the mock repository to test the actual business logic independently
        productService = new ProductService(productRepository);
    }

    @Test
    public void search_shouldFilterByMinPrice() {
        //arrange: create sample products
        Product product1 = new Product();
        product1.setPrice(new BigDecimal("50.00"));

        Product product2 = new Product();
        product2.setPrice(new BigDecimal("100.00"));

        Product product3 = new Product();
        product3.setPrice(new BigDecimal("200.00"));

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2, product3));

        //act: search for products costing $100 or more
        List<Product> actual = productService.search(
                null, new BigDecimal("100.00"), null, null);

        //assert: check that the correct products are returned
        assertEquals(List.of(product2, product3), actual);
    }

    @Test
    public void search_shouldFilterByMaxPrice() {
        //arrange: create sample products
        Product product1 = new Product();
        product1.setPrice(new BigDecimal("50.00"));

        Product product2 = new Product();
        product2.setPrice(new BigDecimal("100.00"));

        Product product3 = new Product();
        product3.setPrice(new BigDecimal("200.00"));

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2, product3));

        //Act: search for products costing $100 or less
        List<Product> actual = productService.search(
                null, null, new BigDecimal("100.00"), null);

        //assert: check that the correct products are returned
        assertEquals(List.of(product1, product2), actual);
    }

    @Test
    public void search_shouldFilterBySubCategory(){

        //instead os setting price, now it is subcategories

        //1. arrange: creates products with different subcategories
        Product product1 = new Product();
        product1.setSubCategory("Black");

        Product product2 = new Product();
        product2.setSubCategory("White");

        Product product3 = new Product();
        product3.setSubCategory("Black");

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2, product3));


        //2. act: search for products in the Black subcategory
        List<Product> actual = productService.search(
                null, null, null, "Black");

        //3. assert: check that correct products are returned
        assertEquals(List.of(product1, product3), actual);
    }

    @Test
    public void search_shouldFilterByMultipleConditions() {
        // this time both set price and set subcategory

        // Arrange
        Product product1 = new Product();
        product1.setSubCategory("Black");
        product1.setPrice(new BigDecimal("50.00"));

        Product product2 = new Product();
        product2.setSubCategory("Black");
        product2.setPrice(new BigDecimal("100.00"));

        Product product3 = new Product();
        product3.setSubCategory("White");
        product3.setPrice(new BigDecimal("100.00"));

        Product product4 = new Product();
        product4.setSubCategory("Black");
        product4.setPrice(new BigDecimal("200.00"));

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2, product3, product4));

        // Act
        List<Product> actual = productService.search(
                null, new BigDecimal("75.00"), new BigDecimal("150.00"), "Black");

        // Assert
        assertEquals(List.of(product2), actual);
    }


    @Test
    public void update_shouldUpdateStock() {
        //arrange: create the existing product
        Product existing = new Product();
        existing.setStock(50);

        //creates the product with the updated stock
        Product updated = new Product();
        updated.setStock(75);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(existing));

        when(productRepository.save(existing))
                .thenReturn(existing);

        //act: update the product
        Product actual = productService.update(1, updated);

        //assert: verify the stock was updated
        assertEquals(75, actual.getStock());
    }








}


