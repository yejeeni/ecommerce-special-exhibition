package com.example.shoppingmall.pattern.repository;

import com.example.shoppingmall.pattern.entity.ProductPatternInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPatternInfoRepository extends JpaRepository<ProductPatternInfo, Long> {
}
