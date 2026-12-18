package com.example.shoppingmall.group.repository;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 기획전 기본 정보에 대한 JPA 리포지토리.
 */
public interface ProductGroupInfoRepository extends JpaRepository<ProductGroupInfo, Long> {
}
