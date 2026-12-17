package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.common.file.FileService;
import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.GroupInfoRequestDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AdminGroupApiServiceImpl implements AdminGroupApiService{

    private final ProductGroupInfoRepository productGroupInfoRepository;
    private final ProductGroupInfoRepository InfoRepository;
    private final ProductGroupProductRepository ProductRepository;
    private final FileService fileService;

    private final String subDir = "group";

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

        entity = productGroupInfoRepository.saveAndFlush(entity);

        return entity.getId();
    }

    @Override
    public void updateGroup(Long id, GroupInfoRequestDto dto, MultipartFile image) {

        ProductGroupInfo entity = productGroupInfoRepository.findById(id)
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

        productGroupInfoRepository.saveAndFlush(entity);
    }
}
