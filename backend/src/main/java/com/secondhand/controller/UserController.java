package com.secondhand.controller;

import com.secondhand.common.Result;
import com.secondhand.dto.UserUpdateDTO;
import com.secondhand.entity.User;
import com.secondhand.security.SecurityUtil;
import com.secondhand.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public Result<User> getProfile() {
        return Result.success(userService.getUserById(SecurityUtil.getCurrentUserId()));
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody UserUpdateDTO dto) {
        return Result.success(userService.updateUser(SecurityUtil.getCurrentUserId(), dto));
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }
}
