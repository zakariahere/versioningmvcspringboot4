package com.example.mvcsb4.controller;


import com.example.mvcsb4.model.Product;
import com.example.mvcsb4.model.ProductV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@Slf4j
public class ProductController {

    public final Map<Integer, Product> products;
    public final Map<Integer, ProductV2> products2;

    {
        products = Map.of(1, Product.builder()
                .id(1)
                .name("RTX-5060")
                .build());
        products2 = Map.of(1, ProductV2.builder()
                .id(2)
                .newName("RTX-5070")
                .build());
    }

    @GetMapping(value = "/{id}", version = "1.0")
    public Product getProductById(@PathVariable Integer id) {
        log.info("Get Product for id {}", id);
        return products.get(id);
    }

    @GetMapping(value = "/{id}", version = "2.0")
    public ProductV2 getProductByIdV2(@PathVariable Integer id) {
        log.info("Get Product for id {}", id);
        return products2.get(id);
    }
}
