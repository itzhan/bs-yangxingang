package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.BusinessException;
import com.secondhand.common.PageResult;
import com.secondhand.dto.ItemDTO;
import com.secondhand.entity.*;
import com.secondhand.mapper.*;
import com.secondhand.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemMapper itemMapper;
    private final ItemImageMapper itemImageMapper;
    private final CategoryMapper categoryMapper;
    private final TradeHistoryMapper tradeHistoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final UserMapper userMapper;

    @Transactional
    public Item publish(Long sellerId, ItemDTO dto) {
        Item item = new Item();
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setOriginalPrice(dto.getOriginalPrice());
        item.setCategoryId(dto.getCategoryId());
        item.setSellerId(sellerId);
        item.setQuality(dto.getQuality() != null ? dto.getQuality() : 8);
        item.setStatus(0); // 待审核
        item.setViewCount(0);
        item.setTradeCount(0);
        item.setCampusArea(dto.getCampusArea());
        itemMapper.insert(item);

        // 保存图片
        if (dto.getImageUrls() != null) {
            for (int i = 0; i < dto.getImageUrls().size(); i++) {
                ItemImage image = new ItemImage();
                image.setItemId(item.getId());
                image.setImageUrl(dto.getImageUrls().get(i));
                image.setSortOrder(i);
                itemImageMapper.insert(image);
            }
        }

        // 记录首次发布到交易历史
        TradeHistory history = new TradeHistory();
        history.setItemId(item.getId());
        history.setToUserId(sellerId);
        history.setTradeTime(LocalDateTime.now());
        history.setTradeRound(1);
        tradeHistoryMapper.insert(history);

        return item;
    }

    @Transactional
    public Item update(Long itemId, Long userId, ItemDTO dto) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");
        if (!item.getSellerId().equals(userId) && !SecurityUtil.isAdmin()) {
            throw new BusinessException("无权修改此物品");
        }
        if (dto.getTitle() != null) item.setTitle(dto.getTitle());
        if (dto.getDescription() != null) item.setDescription(dto.getDescription());
        if (dto.getPrice() != null) item.setPrice(dto.getPrice());
        if (dto.getOriginalPrice() != null) item.setOriginalPrice(dto.getOriginalPrice());
        if (dto.getCategoryId() != null) item.setCategoryId(dto.getCategoryId());
        if (dto.getQuality() != null) item.setQuality(dto.getQuality());
        if (dto.getCampusArea() != null) item.setCampusArea(dto.getCampusArea());
        itemMapper.updateById(item);

        // 更新图片
        if (dto.getImageUrls() != null) {
            itemImageMapper.delete(new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, itemId));
            for (int i = 0; i < dto.getImageUrls().size(); i++) {
                ItemImage image = new ItemImage();
                image.setItemId(itemId);
                image.setImageUrl(dto.getImageUrls().get(i));
                image.setSortOrder(i);
                itemImageMapper.insert(image);
            }
        }
        return item;
    }

    public Map<String, Object> getDetail(Long itemId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");

        // 增加浏览量
        item.setViewCount(item.getViewCount() + 1);
        itemMapper.updateById(item);

        // 获取图片
        List<ItemImage> images = itemImageMapper.selectList(
            new LambdaQueryWrapper<ItemImage>()
                .eq(ItemImage::getItemId, itemId)
                .orderByAsc(ItemImage::getSortOrder));

        // 获取卖家信息
        User seller = userMapper.selectById(item.getSellerId());
        if (seller != null) seller.setPassword(null);

        // 获取分类
        Category category = categoryMapper.selectById(item.getCategoryId());

        // 当前用户是否收藏
        boolean isFavorited = false;
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId != null) {
            Long favCount = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, currentUserId)
                    .eq(Favorite::getItemId, itemId));
            isFavorited = favCount > 0;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("item", item);
        result.put("images", images);
        result.put("seller", seller);
        result.put("category", category);
        result.put("isFavorited", isFavorited);
        return result;
    }

    public PageResult<Map<String, Object>> listItems(int page, int size, Long categoryId,
            String keyword, Integer status, Long sellerId, String sort) {
        Page<Item> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) wrapper.eq(Item::getCategoryId, categoryId);
        if (status != null) {
            wrapper.eq(Item::getStatus, status);
        }
        if (sellerId != null) wrapper.eq(Item::getSellerId, sellerId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Item::getTitle, keyword).or().like(Item::getDescription, keyword));
        }
        if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(Item::getPrice);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(Item::getPrice);
        } else {
            wrapper.orderByDesc(Item::getCreatedAt);
        }

        Page<Item> result = itemMapper.selectPage(pageParam, wrapper);

        // 为每个物品附加首图和卖家信息
        List<Map<String, Object>> records = result.getRecords().stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("item", item);
            // 获取首图
            ItemImage firstImage = itemImageMapper.selectOne(
                new LambdaQueryWrapper<ItemImage>()
                    .eq(ItemImage::getItemId, item.getId())
                    .orderByAsc(ItemImage::getSortOrder)
                    .last("LIMIT 1"));
            map.put("coverImage", firstImage != null ? firstImage.getImageUrl() : null);
            // 获取卖家昵称
            User seller = userMapper.selectById(item.getSellerId());
            map.put("sellerName", seller != null ? seller.getNickname() : "未知");
            map.put("sellerAvatar", seller != null ? seller.getAvatar() : null);
            // 分类名
            Category cat = categoryMapper.selectById(item.getCategoryId());
            map.put("categoryName", cat != null ? cat.getName() : "未分类");
            return map;
        }).toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void deleteItem(Long itemId, Long userId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");
        if (!item.getSellerId().equals(userId) && !SecurityUtil.isAdmin()) {
            throw new BusinessException("无权删除此物品");
        }
        itemMapper.deleteById(itemId);
        itemImageMapper.delete(new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, itemId));
    }

    // ===== 管理端：审核 =====
    public void auditItem(Long itemId, Integer status, String rejectReason) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");
        item.setStatus(status);
        if (status == 4 && rejectReason != null) {
            item.setRejectReason(rejectReason);
        }
        itemMapper.updateById(item);
    }

    // 下架
    public void offShelf(Long itemId, Long userId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");
        if (!item.getSellerId().equals(userId) && !SecurityUtil.isAdmin()) {
            throw new BusinessException("无权操作");
        }
        item.setStatus(3);
        itemMapper.updateById(item);
    }

    // 重新上架
    public void reList(Long itemId, Long userId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new BusinessException("物品不存在");
        if (!item.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        item.setStatus(0); // 重新进入审核
        item.setRejectReason(null);
        itemMapper.updateById(item);
    }
}
