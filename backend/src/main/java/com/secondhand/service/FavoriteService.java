package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.BusinessException;
import com.secondhand.common.PageResult;
import com.secondhand.entity.Favorite;
import com.secondhand.entity.Item;
import com.secondhand.mapper.FavoriteMapper;
import com.secondhand.mapper.ItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ItemMapper itemMapper;

    public void addFavorite(Long userId, Long itemId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");
        Long count = favoriteMapper.selectCount(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getItemId, itemId));
        if (count > 0) throw new BusinessException("已收藏该物品");
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setItemId(itemId);
        favoriteMapper.insert(favorite);
    }

    public void removeFavorite(Long userId, Long itemId) {
        favoriteMapper.delete(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getItemId, itemId));
    }

    public PageResult<Map<String, Object>> listMyFavorites(Long userId, int page, int size) {
        Page<Favorite> pageParam = new Page<>(page, size);
        Page<Favorite> result = favoriteMapper.selectPage(pageParam,
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt));

        List<Map<String, Object>> records = result.getRecords().stream().map(fav -> {
            Map<String, Object> map = new HashMap<>();
            map.put("favorite", fav);
            Item item = itemMapper.selectById(fav.getItemId());
            map.put("item", item);
            return map;
        }).toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public boolean isFavorited(Long userId, Long itemId) {
        return favoriteMapper.selectCount(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getItemId, itemId)) > 0;
    }
}
