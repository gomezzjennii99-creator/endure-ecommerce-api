package org.yearup.service;

import org.yearup.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.Mockito.mock;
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
}


