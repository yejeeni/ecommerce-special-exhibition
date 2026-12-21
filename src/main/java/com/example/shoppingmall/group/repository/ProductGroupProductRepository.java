package com.example.shoppingmall.group.repository;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.entity.ProductGroupProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 기획전-상품 매핑 정보에 대한 JPA 리포지토리.
 */
public interface ProductGroupProductRepository extends JpaRepository<ProductGroupProduct, Long> {
    /**
     * 특정 기획전에 등록된 모든 상품 매핑을 조회한다.
     *
     * @param group 기획전 정보
     * @return 해당 기획전에 등록된 상품 매핑 목록
     */
    List<ProductGroupProduct> findAllByProductGroupInfo(ProductGroupInfo group);
}
