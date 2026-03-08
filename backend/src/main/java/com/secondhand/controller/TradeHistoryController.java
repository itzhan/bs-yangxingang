package com.secondhand.controller;

import com.secondhand.common.Result;
import com.secondhand.service.TradeHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trade-history")
@RequiredArgsConstructor
public class TradeHistoryController {

    private final TradeHistoryService tradeHistoryService;

    @GetMapping("/item/{itemId}")
    public Result<List<Map<String, Object>>> getTradeChain(@PathVariable Long itemId) {
        return Result.success(tradeHistoryService.getTradeChain(itemId));
    }
}
