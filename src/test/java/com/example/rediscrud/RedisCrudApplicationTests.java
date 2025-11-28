package com.example.rediscrud;

import com.example.rediscrud.entity.Product;
import com.example.rediscrud.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class RedisCrudApplicationTests {

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:latest"))
            .withExposedPorts(6379);

    @Autowired
    private ProductService productService;

    @Autowired
    private org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate;

    @Test
    void contextLoads() {
    }

    @Autowired
    private org.springframework.cache.CacheManager cacheManager;

    @Test
    void testCacheMissAndHit() {
        // Create
        Product product = new Product(null, "Test Product", "Description", 100.0);
        Product saved = productService.createProduct(product);
        Long id = saved.getId();

        // First Get (DB hit, Cache put)
        Product fetched1 = productService.getProductById(id);
        assertThat(fetched1.getName()).isEqualTo("Test Product");

        // Verify key still exists
        String cacheKey = "products::" + id;
        assertThat(stringRedisTemplate.hasKey(cacheKey)).isTrue();
    }

    @Test
    void testCacheUpdate() {
        // Create
        Product product = new Product(null, "Update Test", "Desc", 100.0);
        Product saved = productService.createProduct(product);
        Long id = saved.getId();

        // Ensure in cache
        productService.getProductById(id);

        // Update (DB update, Cache put)
        Product updateDetails = new Product(null, "Updated Name", "Desc", 100.0);
        productService.updateProduct(id, updateDetails);

        // Verify cache is updated by fetching again (should be hit)
        Product fetched = productService.getProductById(id);
        assertThat(fetched.getName()).isEqualTo("Updated Name");

        // Verify key still exists
        String cacheKey = "products::" + id;
        assertThat(stringRedisTemplate.hasKey(cacheKey)).isTrue();
    }

    @Test
    void testCacheEviction() {
        // Create
        Product product = new Product(null, "Delete Test", "Desc", 100.0);
        Product saved = productService.createProduct(product);
        Long id = saved.getId();

        // Ensure in cache
        productService.getProductById(id);
        String cacheKey = "products::" + id;
        assertThat(stringRedisTemplate.hasKey(cacheKey)).isTrue();

        // Delete (DB delete, Cache evict)
        productService.deleteProduct(id);

        // Verify key is gone
        assertThat(stringRedisTemplate.hasKey(cacheKey)).isFalse();

        // Verify fetching fails
        try {
            productService.getProductById(id);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Product not found");
        }
    }
}
