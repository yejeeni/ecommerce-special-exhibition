package com.example.shoppingmall.group.service;


import com.example.shoppingmall.group.dto.GroupProductProductDto;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;

import java.util.List;

public interface AdminGroupService {
    ProductGroupInfoDto selectGroup(Long id);

    List<GroupProductProductDto> selectProducts(Long groupId);
}
