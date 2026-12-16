package com.example.shoppingmall.pattern.repository;

import com.example.shoppingmall.pattern.entity.ProductPatternDetail;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPatternDetailRepository extends JpaRepository<ProductPatternDetail, Long> {
  List<ProductPatternDetail> findByProductPatternInfoId(Long patternId);
}
