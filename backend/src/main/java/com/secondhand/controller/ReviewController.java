package com.secondhand.controller;

import com.secondhand.common.PageResult;
import com.secondhand.common.Result;
import com.secondhand.dto.ReviewDTO;
import com.secondhand.entity.Review;
import com.secondhand.security.SecurityUtil;
import com.secondhand.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public Result<Review> createReview(@Valid @RequestBody ReviewDTO dto) {
        return Result.success(reviewService.createReview(SecurityUtil.getCurrentUserId(), dto));
    }

    @GetMapping("/user/{userId}")
    public Result<PageResult<Map<String, Object>>> listUserReviews(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.listReviews(userId, page, size));
    }

    @GetMapping("/my")
    public Result<PageResult<Map<String, Object>>> myReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.listReviews(SecurityUtil.getCurrentUserId(), page, size));
    }
}
