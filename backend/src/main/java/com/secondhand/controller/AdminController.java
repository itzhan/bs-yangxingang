package com.secondhand.controller;

import com.secondhand.common.PageResult;
import com.secondhand.common.Result;
import com.secondhand.dto.AnnouncementDTO;
import com.secondhand.dto.CategoryDTO;
import com.secondhand.dto.UserUpdateDTO;
import com.secondhand.entity.Announcement;
import com.secondhand.entity.Category;
import com.secondhand.entity.User;
import com.secondhand.security.SecurityUtil;
import com.secondhand.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final CategoryService categoryService;
    private final ItemService itemService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final AnnouncementService announcementService;

    // ===== 统计 =====
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        return Result.success(orderService.getStats());
    }

    // ===== 用户管理 =====
    @GetMapping("/users")
    public Result<PageResult<User>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(userService.listUsers(page, size, keyword, status));
    }

    @PutMapping("/users/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/users/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/users/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody UserUpdateDTO dto) {
        return Result.success(userService.updateUser(id, dto));
    }

    // ===== 分类管理 =====
    @PostMapping("/categories")
    public Result<Category> createCategory(@Valid @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.create(dto));
    }

    @PutMapping("/categories/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.update(id, dto));
    }

    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }

    // ===== 物品管理与审核 =====
    @GetMapping("/items")
    public Result<PageResult<Map<String, Object>>> listItems(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(itemService.listItems(page, size, categoryId, keyword, status, null, null));
    }

    @PutMapping("/items/{id}/audit")
    public Result<?> auditItem(@PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String rejectReason) {
        itemService.auditItem(id, status, rejectReason);
        return Result.success();
    }

    @DeleteMapping("/items/{id}")
    public Result<?> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id, SecurityUtil.getCurrentUserId());
        return Result.success();
    }

    // ===== 订单管理 =====
    @GetMapping("/orders")
    public Result<PageResult<Map<String, Object>>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(orderService.listAllOrders(page, size, status, keyword));
    }

    // ===== 评价管理 =====
    @GetMapping("/reviews")
    public Result<PageResult<Map<String, Object>>> listReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.listAllReviews(page, size));
    }

    @DeleteMapping("/reviews/{id}")
    public Result<?> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return Result.success();
    }

    // ===== 公告管理 =====
    @GetMapping("/announcements")
    public Result<PageResult<Announcement>> listAnnouncements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(announcementService.listAll(page, size, keyword));
    }

    @PostMapping("/announcements")
    public Result<Announcement> createAnnouncement(@Valid @RequestBody AnnouncementDTO dto) {
        return Result.success(announcementService.create(SecurityUtil.getCurrentUserId(), dto));
    }

    @PutMapping("/announcements/{id}")
    public Result<Announcement> updateAnnouncement(@PathVariable Long id, @Valid @RequestBody AnnouncementDTO dto) {
        return Result.success(announcementService.update(id, dto));
    }

    @DeleteMapping("/announcements/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.success();
    }
}
