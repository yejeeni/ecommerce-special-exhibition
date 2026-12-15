package com.example.shoppingmall.product.repository;

import com.example.shoppingmall.product.entity.ProductInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductInfoRepository extends JpaRepository<ProductInfo, Long> {
}
