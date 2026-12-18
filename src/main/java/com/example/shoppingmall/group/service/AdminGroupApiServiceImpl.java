package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.common.file.FileService;
import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.GroupInfoRequestDto;
import com.example.shoppingmall.group.dto.SaveProductsDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.entity.ProductGroupProduct;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import com.example.shoppingmall.product.entity.ProductInfo;
import com.example.shoppingmall.product.repository.ProductInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminGroupApiServiceImpl implements AdminGroupApiService{

    private final ProductGroupInfoRepository InfoRepository;
    private final ProductGroupProductRepository productRepository;
    private final FileService fileService;

    private final String subDir = "group";
    private final ProductInfoRepository productInfoRepository;

    @Override
    public Long saveGroup(GroupInfoRequestDto dto, MultipartFile image) {

        String storedPath = fileService.storeFile(image, subDir);

        ProductGroupInfo entity = ProductGroupInfo.builder()
                .brand(dto.getBrand())
                .theme(dto.getTheme())
                .name(dto.getName())
                .image(storedPath)
                .visible(dto.getVisible())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .discountRate(dto.getDiscountRate())
                .build();

        entity = InfoRepository.saveAndFlush(entity);

        return entity.getId();
    }

    @Override
    public void updateGroup(Long id, GroupInfoRequestDto dto, MultipartFile image) {

        ProductGroupInfo entity = InfoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

        String storedPath = entity.getImage();
        if(!image.isEmpty()) {
            fileService.deleteFile(storedPath);
            storedPath = fileService.storeFile(image, subDir);
        }

        entity.setBrand(dto.getBrand());
        entity.setTheme(dto.getTheme());
        entity.setName(dto.getName());
        entity.setImage(storedPath);
        entity.setVisible(dto.getVisible());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setDiscountRate(dto.getDiscountRate());

        InfoRepository.saveAndFlush(entity);
    }

    @Override
    public void saveProducts(Long groupId, SaveProductsDto dto) {
        if (dto == null
                || (isEmpty(dto.getUpdated()) && isEmpty(dto.getDeleted()) && isEmpty(dto.getAdded()))) {
            return;
        }

        ProductGroupInfo group = InfoRepository.findById(groupId).orElseThrow(
                () -> new BusinessException(ErrorCode.GROUP_NOT_FOUND)
        );

        List<ProductGroupProduct> curGroupProducts = productRepository.findAllByProductGroupInfo(group);
        Set<Long> currentProductIds = curGroupProducts.stream()
                .map(pgp -> pgp.getProductInfo().getId())
                .collect(Collectors.toSet());

        Set<Long> updatedIdsInRequest = new HashSet<>();
        Set<Long> deleteProductIds = new HashSet<>();
        Set<Long> addedIdsInRequest = new HashSet<>();

        try {
            // 업데이트 -> 삭제 -> 추가
            if (!isEmpty(dto.getUpdated())) {
                for (SaveProductsDto.GroupProduct product : dto.getUpdated()) {
                    validateGroupProduct(product);
                    validateProductInGroupBrand(product.getProductId(), group);
                    if (!updatedIdsInRequest.add(product.getProductId())) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_DUPLICATE_REQUEST);
                    }
                    if (!currentProductIds.contains(product.getProductId())) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_NOT_FOUND);
                    }
                }

                Map<Long, Boolean> visibleByProductId = dto.getUpdated().stream()
                        .collect(Collectors.toMap(
                                SaveProductsDto.GroupProduct::getProductId,
                                SaveProductsDto.GroupProduct::getVisible,
                                (prev, next) -> next
                        ));

                curGroupProducts.stream()
                        .filter(pgp -> visibleByProductId.containsKey(pgp.getProductInfo().getId()))
                        .forEach(pgp -> pgp.changeVisible(visibleByProductId.get(pgp.getProductInfo().getId())));
            }

            if (!isEmpty(dto.getDeleted())) {
                for (Long productId : dto.getDeleted()) {
                    if (productId == null) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_REQUEST_INVALID);
                    }
                    validateProductInGroupBrand(productId, group);
                    if (!deleteProductIds.add(productId)) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_DUPLICATE_REQUEST);
                    }
                    if (!currentProductIds.contains(productId)) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_NOT_FOUND);
                    }
                }

                curGroupProducts.stream()
                        .filter(pgp -> deleteProductIds.contains(pgp.getProductInfo().getId()))
                        .forEach(productRepository::delete);
            }

            if (!isEmpty(dto.getAdded())) {
                for (SaveProductsDto.GroupProduct product : dto.getAdded()) {
                    validateGroupProduct(product);
                    ProductInfo brandProduct = validateProductInGroupBrand(product.getProductId(), group);

                    if (deleteProductIds.contains(product.getProductId())) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_DELETE_ADD_CONFLICT);
                    }
                    if (!addedIdsInRequest.add(product.getProductId())) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_DUPLICATE_REQUEST);
                    }
                    if (currentProductIds.contains(product.getProductId())) {
                        throw new BusinessException(ErrorCode.GROUP_PRODUCT_ALREADY_EXISTS);
                    }

                    ProductGroupProduct addEntity = ProductGroupProduct.builder()
                            .productGroupInfo(group)
                            .productInfo(brandProduct)
                            .visible(product.getVisible())
                            .build();

                    productRepository.save(addEntity);
                }
            }

            productRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.GROUP_PRODUCT_SAVE_FAILED);
        }
    }

    private boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

    private void validateGroupProduct(SaveProductsDto.GroupProduct product) {
        if (product == null || product.getProductId() == null || product.getVisible() == null) {
            throw new BusinessException(ErrorCode.GROUP_PRODUCT_REQUEST_INVALID);
        }
    }

    private ProductInfo validateProductInGroupBrand(Long productId, ProductGroupInfo group) {
        ProductInfo product = productInfoRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!group.getBrand().equals(product.getBrand())) {
            throw new BusinessException(ErrorCode.GROUP_PRODUCT_BRAND_MISMATCH);
        }

        return product;
    }
}
