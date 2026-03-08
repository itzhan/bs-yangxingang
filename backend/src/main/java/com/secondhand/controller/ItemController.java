package com.secondhand.controller;

import com.secondhand.common.PageResult;
import com.secondhand.common.Result;
import com.secondhand.dto.ItemDTO;
import com.secondhand.entity.Item;
import com.secondhand.security.SecurityUtil;
import com.secondhand.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> listItems(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) String sort) {
        return Result.success(itemService.listItems(page, size, categoryId, keyword, status, sellerId, sort));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        return Result.success(itemService.getDetail(id));
    }

    @PostMapping
    public Result<Item> publish(@Valid @RequestBody ItemDTO dto) {
        return Result.success(itemService.publish(SecurityUtil.getCurrentUserId(), dto));
    }

    @PutMapping("/{id}")
    public Result<Item> update(@PathVariable Long id, @Valid @RequestBody ItemDTO dto) {
        return Result.success(itemService.update(id, SecurityUtil.getCurrentUserId(), dto));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        itemService.deleteItem(id, SecurityUtil.getCurrentUserId());
        return Result.success();
    }

    @PutMapping("/{id}/off-shelf")
    public Result<?> offShelf(@PathVariable Long id) {
        itemService.offShelf(id, SecurityUtil.getCurrentUserId());
        return Result.success();
    }

    @PutMapping("/{id}/re-list")
    public Result<?> reList(@PathVariable Long id) {
        itemService.reList(id, SecurityUtil.getCurrentUserId());
        return Result.success();
    }

    @GetMapping("/my")
    public Result<PageResult<Map<String, Object>>> myItems(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(itemService.listItems(page, size, null, null, status,
                SecurityUtil.getCurrentUserId(), null));
    }
}
