package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.entity.TradeHistory;
import com.secondhand.entity.User;
import com.secondhand.mapper.TradeHistoryMapper;
import com.secondhand.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TradeHistoryService {

    private final TradeHistoryMapper tradeHistoryMapper;
    private final UserMapper userMapper;

    public List<Map<String, Object>> getTradeChain(Long itemId) {
        List<TradeHistory> histories = tradeHistoryMapper.selectList(
            new LambdaQueryWrapper<TradeHistory>()
                .eq(TradeHistory::getItemId, itemId)
                .orderByAsc(TradeHistory::getTradeRound));

        return histories.stream().map(h -> {
            Map<String, Object> map = new HashMap<>();
            map.put("history", h);
            if (h.getFromUserId() != null) {
                User from = userMapper.selectById(h.getFromUserId());
                map.put("fromUserName", from != null ? from.getNickname() : "未知");
            }
            User to = userMapper.selectById(h.getToUserId());
            map.put("toUserName", to != null ? to.getNickname() : "未知");
            return map;
        }).toList();
    }
}
