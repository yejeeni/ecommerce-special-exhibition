package com.example.shoppingmall.group.repository;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.entity.ProductGroupProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductGroupProductRepository extends JpaRepository<ProductGroupProduct, Long> {
    List<ProductGroupProduct> findAllByProductGroupInfo(ProductGroupInfo group);
}
