package com.secondhand.controller;

import com.secondhand.common.PageResult;
import com.secondhand.common.Result;
import com.secondhand.security.SecurityUtil;
import com.secondhand.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{itemId}")
    public Result<?> addFavorite(@PathVariable Long itemId) {
        favoriteService.addFavorite(SecurityUtil.getCurrentUserId(), itemId);
        return Result.success("收藏成功");
    }

    @DeleteMapping("/{itemId}")
    public Result<?> removeFavorite(@PathVariable Long itemId) {
        favoriteService.removeFavorite(SecurityUtil.getCurrentUserId(), itemId);
        return Result.success("取消收藏");
    }

    @GetMapping
    public Result<PageResult<Map<String, Object>>> myFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(favoriteService.listMyFavorites(SecurityUtil.getCurrentUserId(), page, size));
    }

    @GetMapping("/check/{itemId}")
    public Result<Boolean> checkFavorite(@PathVariable Long itemId) {
        return Result.success(favoriteService.isFavorited(SecurityUtil.getCurrentUserId(), itemId));
    }
}
