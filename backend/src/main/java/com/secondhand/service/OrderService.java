package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.BusinessException;
import com.secondhand.common.PageResult;
import com.secondhand.dto.OrderDTO;
import com.secondhand.entity.*;
import com.secondhand.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;
    private final TradeHistoryMapper tradeHistoryMapper;
    private final ReviewMapper reviewMapper;

    @Transactional
    public Order createOrder(Long buyerId, OrderDTO dto) {
        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null) throw new BusinessException("物品不存在");
        if (item.getStatus() != 1) throw new BusinessException("物品不在售");
        if (item.getSellerId().equals(buyerId)) throw new BusinessException("不能购买自己的物品");

        // 检查是否已有待处理的订单
        Long existingCount = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getItemId, item.getId())
                .eq(Order::getBuyerId, buyerId)
                .in(Order::getStatus, 0, 1, 2));
        if (existingCount > 0) throw new BusinessException("已有进行中的订单");

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setItemId(item.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(item.getSellerId());
        order.setPrice(item.getPrice());
        order.setStatus(0); // 待支付
        order.setRemark(dto.getRemark());
        order.setAddress(dto.getAddress());
        orderMapper.insert(order);
        return order;
    }

    // 支付（模拟）
    @Transactional
    public void pay(Long orderId, Long userId) {
        Order order = getOrderWithAuth(orderId, userId, true);
        if (order.getStatus() != 0) throw new BusinessException("订单状态不允许支付");
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    // 发货
    @Transactional
    public void ship(Long orderId, Long userId) {
        Order order = getOrderWithAuth(orderId, userId, false);
        if (order.getStatus() != 1) throw new BusinessException("订单状态不允许发货");
        order.setStatus(2);
        order.setShipTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    // 确认收货
    @Transactional
    public void confirm(Long orderId, Long userId) {
        Order order = getOrderWithAuth(orderId, userId, true);
        if (order.getStatus() != 2) throw new BusinessException("订单状态不允许确认");
        order.setStatus(3);
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 物品标记已售
        Item item = itemMapper.selectById(order.getItemId());
        if (item != null) {
            item.setStatus(2); // 已售出
            item.setTradeCount(item.getTradeCount() + 1);
            itemMapper.updateById(item);

            // 记录交易历史
            TradeHistory history = new TradeHistory();
            history.setItemId(item.getId());
            history.setOrderId(orderId);
            history.setFromUserId(order.getSellerId());
            history.setToUserId(order.getBuyerId());
            history.setPrice(order.getPrice());
            history.setTradeTime(LocalDateTime.now());
            // 计算第几手
            Long maxRound = tradeHistoryMapper.selectCount(
                new LambdaQueryWrapper<TradeHistory>().eq(TradeHistory::getItemId, item.getId()));
            history.setTradeRound(maxRound.intValue() + 1);
            tradeHistoryMapper.insert(history);
        }
    }

    // 取消订单
    @Transactional
    public void cancel(Long orderId, Long userId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() > 2) throw new BusinessException("订单状态不允许取消");
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        orderMapper.updateById(order);
    }

    public Map<String, Object> getOrderDetail(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");

        Item item = itemMapper.selectById(order.getItemId());
        User buyer = userMapper.selectById(order.getBuyerId());
        User seller = userMapper.selectById(order.getSellerId());
        if (buyer != null) buyer.setPassword(null);
        if (seller != null) seller.setPassword(null);

        // 查询是否已评价
        boolean buyerReviewed = reviewMapper.selectCount(
            new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .eq(Review::getReviewerId, order.getBuyerId())) > 0;
        boolean sellerReviewed = reviewMapper.selectCount(
            new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .eq(Review::getReviewerId, order.getSellerId())) > 0;

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("item", item);
        result.put("buyer", buyer);
        result.put("seller", seller);
        result.put("buyerReviewed", buyerReviewed);
        result.put("sellerReviewed", sellerReviewed);
        return result;
    }

    public PageResult<Map<String, Object>> listOrders(int page, int size, Long userId,
            Integer status, String role) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            if ("buyer".equals(role)) {
                wrapper.eq(Order::getBuyerId, userId);
            } else if ("seller".equals(role)) {
                wrapper.eq(Order::getSellerId, userId);
            } else {
                wrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId));
            }
        }
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreatedAt);

        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(order -> {
            Map<String, Object> map = new HashMap<>();
            map.put("order", order);
            Item item = itemMapper.selectById(order.getItemId());
            map.put("itemTitle", item != null ? item.getTitle() : "已删除");
            User buyer = userMapper.selectById(order.getBuyerId());
            map.put("buyerName", buyer != null ? buyer.getNickname() : "未知");
            User seller = userMapper.selectById(order.getSellerId());
            map.put("sellerName", seller != null ? seller.getNickname() : "未知");
            return map;
        }).toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    // 管理端：所有订单列表
    public PageResult<Map<String, Object>> listAllOrders(int page, int size, Integer status, String keyword) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Order::getStatus, status);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Order::getOrderNo, keyword);
        }
        wrapper.orderByDesc(Order::getCreatedAt);

        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(order -> {
            Map<String, Object> map = new HashMap<>();
            map.put("order", order);
            Item item = itemMapper.selectById(order.getItemId());
            map.put("itemTitle", item != null ? item.getTitle() : "已删除");
            User buyer = userMapper.selectById(order.getBuyerId());
            map.put("buyerName", buyer != null ? buyer.getNickname() : "未知");
            User seller = userMapper.selectById(order.getSellerId());
            map.put("sellerName", seller != null ? seller.getNickname() : "未知");
            return map;
        }).toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    // 统计
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orderMapper.selectCount(null));
        stats.put("completedOrders", orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3)));
        stats.put("pendingOrders", orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().in(Order::getStatus, 0, 1, 2)));
        stats.put("cancelledOrders", orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getStatus, 4)));
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalItems", itemMapper.selectCount(null));
        stats.put("onSaleItems", itemMapper.selectCount(
            new LambdaQueryWrapper<Item>().eq(Item::getStatus, 1)));
        stats.put("pendingAuditItems", itemMapper.selectCount(
            new LambdaQueryWrapper<Item>().eq(Item::getStatus, 0)));
        return stats;
    }

    private Order getOrderWithAuth(Long orderId, Long userId, boolean isBuyer) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");
        if (isBuyer && !order.getBuyerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!isBuyer && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        return order;
    }

    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
