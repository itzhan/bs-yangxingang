package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.BusinessException;
import com.secondhand.common.PageResult;
import com.secondhand.dto.AnnouncementDTO;
import com.secondhand.entity.Announcement;
import com.secondhand.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public List<Announcement> listPublished() {
        return announcementMapper.selectList(
            new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, 1)
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getCreatedAt));
    }

    public Announcement getById(Long id) {
        Announcement ann = announcementMapper.selectById(id);
        if (ann == null) throw new BusinessException("公告不存在");
        return ann;
    }

    public PageResult<Announcement> listAll(int page, int size, String keyword) {
        Page<Announcement> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Announcement::getTitle, keyword);
        }
        wrapper.orderByDesc(Announcement::getCreatedAt);
        return new PageResult<>(announcementMapper.selectPage(pageParam, wrapper));
    }

    public Announcement create(Long publisherId, AnnouncementDTO dto) {
        Announcement ann = new Announcement();
        ann.setTitle(dto.getTitle());
        ann.setContent(dto.getContent());
        ann.setType(dto.getType() != null ? dto.getType() : 0);
        ann.setIsTop(dto.getIsTop() != null ? dto.getIsTop() : 0);
        ann.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        ann.setPublisherId(publisherId);
        announcementMapper.insert(ann);
        return ann;
    }

    public Announcement update(Long id, AnnouncementDTO dto) {
        Announcement ann = announcementMapper.selectById(id);
        if (ann == null) throw new BusinessException("公告不存在");
        if (dto.getTitle() != null) ann.setTitle(dto.getTitle());
        if (dto.getContent() != null) ann.setContent(dto.getContent());
        if (dto.getType() != null) ann.setType(dto.getType());
        if (dto.getIsTop() != null) ann.setIsTop(dto.getIsTop());
        if (dto.getStatus() != null) ann.setStatus(dto.getStatus());
        announcementMapper.updateById(ann);
        return ann;
    }

    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }
}
