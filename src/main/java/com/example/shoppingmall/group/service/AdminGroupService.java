package com.example.shoppingmall.group.service;


import com.example.shoppingmall.group.dto.ProductGroupInfoDto;

public interface AdminGroupService {
    ProductGroupInfoDto selectGroup(String id);
}
