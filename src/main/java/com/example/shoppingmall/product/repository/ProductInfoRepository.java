package com.example.shoppingmall.product.repository;

import com.example.shoppingmall.product.entity.ProductInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductInfoRepository extends JpaRepository<ProductInfo, Long> {
    List<ProductInfo> findAllByBrand(String brand);

    @Query(
            value = "select p " +
                    "from ProductGroupProduct pgp " +
                    "join pgp.productInfo p " +
                    "where pgp.productGroupInfo.id = :groupId " +
                    "and pgp.visible = true",
            countQuery = "select count(pgp) " +
                        "from ProductGroupProduct pgp " +
                        "where pgp.productGroupInfo.id = :groupId " +
                        "and pgp.visible = true"
    )
    Page<ProductInfo> findVisibleProductsByGroupId(Long groupId, PageRequest pageable);
}
