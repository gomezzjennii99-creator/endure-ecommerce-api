package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ProductRepositoryTest
{
    @Autowired
    private ProductRepository productRepository;

    @Test
    public void getById_shouldReturn_theCorrectProduct()
    {
        // arrange
        int productId = 1;

        // act
        Product actual = productRepository.findById(productId).orElse(null);

        // assert
        assertNotNull(actual, "Because product 1 should exist in the test database.");
        assertEquals(new BigDecimal("499.99"), actual.getPrice(), "Because I tried to get product 1 from the database.");
    }

    @Test
    public void findByCategoryId_shouldReturnCorrectProducts()
    {
        //arrange -  set the category ID to 1 (Electronics)
        int categoryId = 1;

        //act - calls findByCategoryID() method to retrieve the products
        List<Product> actual = productRepository.findByCategoryId(categoryId);

        //assert - verifies that exactly three products are returned and that each product belongs to category 1
        assertEquals(3, actual.size());

        for (Product product : actual)
        {
            assertEquals(categoryId, product.getCategoryId());
        }
    }
}

