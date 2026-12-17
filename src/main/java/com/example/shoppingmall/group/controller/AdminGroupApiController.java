package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.global.common.Result;
import com.example.shoppingmall.group.dto.GroupInfoRequestDto;
import com.example.shoppingmall.group.service.AdminGroupApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/group/")
public class AdminGroupApiController {

    private final AdminGroupApiService groupService;

    @PostMapping("form")
    public ResponseEntity<Result<Long>> saveGroup(
        @ModelAttribute GroupInfoRequestDto dto,
        @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        Long id = groupService.saveGroup(dto, image);
        return ResponseEntity.ok(new Result<>(id));
    }

    @PutMapping("form/{id}")
    public ResponseEntity<Result<Long>> modifyGroup(
            @PathVariable("id") Long id,
            @ModelAttribute GroupInfoRequestDto dto,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        groupService.updateGroup(id, dto, image);
        return ResponseEntity.ok(new Result<>(id));
    }
}
