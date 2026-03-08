package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.BusinessException;
import com.secondhand.common.PageResult;
import com.secondhand.dto.ReviewDTO;
import com.secondhand.entity.Order;
import com.secondhand.entity.Review;
import com.secondhand.entity.User;
import com.secondhand.mapper.OrderMapper;
import com.secondhand.mapper.ReviewMapper;
import com.secondhand.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    @Transactional
    public Review createReview(Long reviewerId, ReviewDTO dto) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) throw new BusinessException("订单不存在");
        if (order.getStatus() != 3) throw new BusinessException("订单未完成，无法评价");
        if (!order.getBuyerId().equals(reviewerId) && !order.getSellerId().equals(reviewerId)) {
            throw new BusinessException("只有交易双方可以评价");
        }

        // 检查是否已评价
        Long count = reviewMapper.selectCount(
            new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, dto.getOrderId())
                .eq(Review::getReviewerId, reviewerId));
        if (count > 0) throw new BusinessException("已评价过该订单");

        // 确定被评价方
        Long targetId = order.getBuyerId().equals(reviewerId) ? order.getSellerId() : order.getBuyerId();

        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setReviewerId(reviewerId);
        review.setTargetId(targetId);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        reviewMapper.insert(review);

        // 更新被评价人的信用评分
        updateCreditScore(targetId);

        return review;
    }

    public PageResult<Map<String, Object>> listReviews(Long targetId, int page, int size) {
        Page<Review> pageParam = new Page<>(page, size);
        Page<Review> result = reviewMapper.selectPage(pageParam,
            new LambdaQueryWrapper<Review>()
                .eq(Review::getTargetId, targetId)
                .orderByDesc(Review::getCreatedAt));

        List<Map<String, Object>> records = result.getRecords().stream().map(review -> {
            Map<String, Object> map = new HashMap<>();
            map.put("review", review);
            User reviewer = userMapper.selectById(review.getReviewerId());
            map.put("reviewerName", reviewer != null ? reviewer.getNickname() : "未知");
            map.put("reviewerAvatar", reviewer != null ? reviewer.getAvatar() : null);
            return map;
        }).toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    // 管理端：所有评价
    public PageResult<Map<String, Object>> listAllReviews(int page, int size) {
        Page<Review> pageParam = new Page<>(page, size);
        Page<Review> result = reviewMapper.selectPage(pageParam,
            new LambdaQueryWrapper<Review>().orderByDesc(Review::getCreatedAt));

        List<Map<String, Object>> records = result.getRecords().stream().map(review -> {
            Map<String, Object> map = new HashMap<>();
            map.put("review", review);
            User reviewer = userMapper.selectById(review.getReviewerId());
            map.put("reviewerName", reviewer != null ? reviewer.getNickname() : "未知");
            User target = userMapper.selectById(review.getTargetId());
            map.put("targetName", target != null ? target.getNickname() : "未知");
            return map;
        }).toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void deleteReview(Long reviewId) {
        reviewMapper.deleteById(reviewId);
    }

    private void updateCreditScore(Long userId) {
        List<Review> reviews = reviewMapper.selectList(
            new LambdaQueryWrapper<Review>().eq(Review::getTargetId, userId));
        if (reviews.isEmpty()) return;

        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(5.0);
        BigDecimal score = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);

        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setCreditScore(score);
            userMapper.updateById(user);
        }
    }
}
