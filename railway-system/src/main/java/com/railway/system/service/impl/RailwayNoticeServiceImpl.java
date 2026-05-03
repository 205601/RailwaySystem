package com.railway.system.service.impl;

import com.railway.common.exception.BusinessException;
import com.railway.system.domain.RailwayNotice;
import com.railway.system.mapper.RailwayNoticeMapper;
import com.railway.system.service.RailwayNoticeService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RailwayNoticeServiceImpl implements RailwayNoticeService {

    private final RailwayNoticeMapper noticeMapper;

    public RailwayNoticeServiceImpl(RailwayNoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public List<Map<String, Object>> noticeList(Integer status) {
        return noticeMapper.noticeList(status);
    }

    @Override
    public Map<String, Object> createNotice(Map<String, Object> body) {
        String title = str(body.get("title"));
        String content = str(body.get("content"));
        if (!StringUtils.hasText(title) || !StringUtils.hasText(content)) {
            throw new BusinessException("公告标题和内容不能为空");
        }
        Integer status = intValue(body.get("status"));
        Long publisherId = longValue(body.get("publisherId"));
        RailwayNotice notice = new RailwayNotice();
        notice.setTitle(title.trim());
        notice.setContent(content.trim());
        notice.setLevel(intValue(body.get("level")) == null ? 2 : intValue(body.get("level")));
        notice.setPublishScope(str(body.get("publishScope")));
        notice.setPublisherId(publisherId);
        notice.setStatus(status == null ? 2 : status);
        if (notice.getStatus() == 2) {
            notice.setPublishTime(LocalDateTime.now());
        }
        notice.setCreateBy(operatorName(body));
        notice.setCreateTime(LocalDateTime.now());
        noticeMapper.insert(notice);
        return Map.of("noticeId", notice.getNoticeId(), "status", "已保存");
    }

    @Override
    public Map<String, Object> updateStatus(Long noticeId, Integer status, String operatorName) {
        if (noticeId == null || noticeId <= 0) {
            throw new BusinessException("公告ID不能为空");
        }
        if (status == null || (status != 1 && status != 2 && status != 3)) {
            throw new BusinessException("状态仅支持草稿、发布、下线");
        }
        RailwayNotice notice = noticeMapper.selectById(noticeId);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        RailwayNotice update = new RailwayNotice();
        update.setNoticeId(noticeId);
        update.setStatus(status);
        if (status == 2) {
            update.setPublishTime(LocalDateTime.now());
        }
        update.setUpdateBy(StringUtils.hasText(operatorName) ? operatorName.trim() : "admin");
        update.setUpdateTime(LocalDateTime.now());
        noticeMapper.updateById(update);
        return Map.of("noticeId", noticeId, "status", status);
    }

    @Override
    public Map<String, Object> deleteNotice(Long noticeId) {
        if (noticeId == null || noticeId <= 0) {
            throw new BusinessException("公告ID不能为空");
        }
        RailwayNotice notice = noticeMapper.selectById(noticeId);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        noticeMapper.deleteById(noticeId);
        return Map.of("noticeId", noticeId, "deleted", true);
    }

    private String operatorName(Map<String, Object> body) {
        String operatorName = str(body.get("operatorName"));
        return StringUtils.hasText(operatorName) ? operatorName.trim() : "admin";
    }

    private Long longValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private Integer intValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }
}
