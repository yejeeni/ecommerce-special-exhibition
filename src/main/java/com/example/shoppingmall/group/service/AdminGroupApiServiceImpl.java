package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.common.file.FileService;
import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.AdminGroupInfoRequestDto;
import com.example.shoppingmall.group.dto.AdminSaveProductsDto;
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

/**
 * 관리자 기획전 쓰기 서비스 구현체.
 * 기획전 생성·수정, 이미지 저장, 기획전 상품 변경분 반영을 트랜잭션으로 처리한다.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AdminGroupApiServiceImpl implements AdminGroupApiService{

    private final ProductGroupInfoRepository InfoRepository;
    private final ProductGroupProductRepository productRepository;
    private final FileService fileService;

    private final String subDir = "group";
    private final ProductInfoRepository productInfoRepository;

    /**
     * 이미지를 저장하고 새 기획전을 생성한다.
     *
     * @param dto   기획전 생성 요청 정보
     * @param image 기획전 대표 이미지
     * @return 저장된 기획전 ID
     */
    @Override
    public Long saveGroup(AdminGroupInfoRequestDto dto, MultipartFile image) {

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

    /**
     * 기획전 정보를 수정하고 이미지가 전달된 경우 대표 이미지를 교체한다.
     *
     * @param id    수정할 기획전 ID
     * @param dto   기획전 수정 요청 정보
     * @param image 교체할 대표 이미지. 비어 있으면 기존 이미지를 유지한다.
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    @Override
    public void updateGroup(Long id, AdminGroupInfoRequestDto dto, MultipartFile image) {

        ProductGroupInfo entity = InfoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

        entity.setBrand(dto.getBrand());
        entity.setTheme(dto.getTheme());
        entity.setName(dto.getName());
        entity.setVisible(dto.getVisible());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setDiscountRate(dto.getDiscountRate());

        String storedPath = entity.getImage();
        if(image != null) {
            fileService.deleteFile(storedPath);
            storedPath = fileService.storeFile(image, subDir);
            entity.setImage(storedPath);
        }

        InfoRepository.saveAndFlush(entity);
    }

    /**
     * 기획전 상품 변경분을 순서대로 반영한다.
     * 업데이트 → 삭제 → 추가 순으로 처리하며, 브랜드·중복·매핑 상태를 검증한 뒤 저장한다.
     *
     * @param groupId 기획전 ID
     * @param dto     추가·수정·삭제할 상품 목록
     * @throws BusinessException 요청 값이 올바르지 않거나(REQUEST_INVALID), 상품/PRODUCT_NOT_FOUND,
     *                           기획전 매핑(GROUP_PRODUCT_NOT_FOUND), 브랜드(BRAND_MISMATCH),
     *                           중복(DUPLICATE_REQUEST/ALREADY_EXISTS/DELETE_ADD_CONFLICT),
     *                           저장 실패(SAVE_FAILED)에 해당하는 경우
     */
    @Override
    public void saveProducts(Long groupId, AdminSaveProductsDto dto) {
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
                for (AdminSaveProductsDto.GroupProduct product : dto.getUpdated()) {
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
                                AdminSaveProductsDto.GroupProduct::getProductId,
                                AdminSaveProductsDto.GroupProduct::getVisible,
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
                for (AdminSaveProductsDto.GroupProduct product : dto.getAdded()) {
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

    /**
     * 리스트가 null이거나 비어 있는지 확인한다.
     *
     * @param list 확인할 리스트
     * @return null이거나 비어 있으면 true, 그렇지 않으면 false
     */
    private boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

    /**
     * 상품 변경 요청 항목의 필수 값을 검증한다.
     *
     * @param product 검증할 상품 변경 항목
     * @throws BusinessException product가 null이거나 productId/visible이 없을 경우
     */
    private void validateGroupProduct(AdminSaveProductsDto.GroupProduct product) {
        if (product == null || product.getProductId() == null || product.getVisible() == null) {
            throw new BusinessException(ErrorCode.GROUP_PRODUCT_REQUEST_INVALID);
        }
    }

    /**
     * 상품이 존재하고 기획전 브랜드와 일치하는지 검증한다.
     *
     * @param productId 검증할 상품 ID
     * @param group     기획전 정보
     * @return 조회된 상품 정보
     * @throws BusinessException 상품이 없거나 기획전 브랜드와 다를 경우
     */
    private ProductInfo validateProductInGroupBrand(Long productId, ProductGroupInfo group) {
        ProductInfo product = productInfoRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!group.getBrand().equals(product.getBrand())) {
            throw new BusinessException(ErrorCode.GROUP_PRODUCT_BRAND_MISMATCH);
        }

        return product;
    }
}
