package com.example.shoppingmall.group.service;

import com.example.shoppingmall.group.dto.GroupInfoRequestDto;
import org.springframework.web.multipart.MultipartFile;

public interface AdminGroupApiService {
    Long saveGroup(GroupInfoRequestDto dto, MultipartFile image);

    void updateGroup(Long id, GroupInfoRequestDto dto, MultipartFile image);
}
