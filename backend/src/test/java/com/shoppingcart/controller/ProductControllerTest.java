package com.shoppingcart.controller;

import com.shoppingcart.dto.response.PageResponse;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class ProductControllerTest extends AbstractIntegrationTest {

    @Autowired
    TestRestTemplate rest;

    @Test
    void listProducts_returnsPage() {
        ResponseEntity<PageResponse> res = rest.exchange(
                "/api/v1/products?page=0&size=10",
                HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().page()).isEqualTo(0);
        assertThat(res.getBody().size()).isEqualTo(10);
    }

    @Test
    void getProduct_withUnknownId_returns404() {
        ResponseEntity<String> res = rest.getForEntity(
                "/api/v1/products/00000000-0000-0000-0000-000000000000", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void listProducts_withCategoryFilter_returnsFilteredPage() {
        ResponseEntity<PageResponse> res = rest.exchange(
                "/api/v1/products?category=electronics&page=0&size=5",
                HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
