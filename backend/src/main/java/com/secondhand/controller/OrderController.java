package com.secondhand.controller;

import com.secondhand.common.PageResult;
import com.secondhand.common.Result;
import com.secondhand.dto.OrderDTO;
import com.secondhand.entity.Order;
import com.secondhand.security.SecurityUtil;
import com.secondhand.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody OrderDTO dto) {
        return Result.success(orderService.createOrder(SecurityUtil.getCurrentUserId(), dto));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id, SecurityUtil.getCurrentUserId()));
    }

    @PutMapping("/{id}/pay")
    public Result<?> pay(@PathVariable Long id) {
        orderService.pay(id, SecurityUtil.getCurrentUserId());
        return Result.success("支付成功");
    }

    @PutMapping("/{id}/ship")
    public Result<?> ship(@PathVariable Long id) {
        orderService.ship(id, SecurityUtil.getCurrentUserId());
        return Result.success("发货成功");
    }

    @PutMapping("/{id}/confirm")
    public Result<?> confirm(@PathVariable Long id) {
        orderService.confirm(id, SecurityUtil.getCurrentUserId());
        return Result.success("确认收货成功");
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        orderService.cancel(id, SecurityUtil.getCurrentUserId(), reason);
        return Result.success("订单已取消");
    }

    @GetMapping("/my")
    public Result<PageResult<Map<String, Object>>> myOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "all") String role) {
        return Result.success(orderService.listOrders(page, size, SecurityUtil.getCurrentUserId(), status, role));
    }
}
