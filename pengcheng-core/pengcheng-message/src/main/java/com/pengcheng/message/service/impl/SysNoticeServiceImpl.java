package com.pengcheng.message.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pengcheng.message.entity.SysNotice;
import com.pengcheng.system.entity.SysUser;
import com.pengcheng.message.entity.SysUserNotice;
import com.pengcheng.message.mapper.SysNoticeMapper;
import com.pengcheng.system.mapper.SysUserMapper;
import com.pengcheng.message.mapper.SysUserNoticeMapper;
import com.pengcheng.message.service.SysNoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统通知服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysNoticeServiceImpl implements SysNoticeService {

    private final SysNoticeMapper noticeMapper;
    private final SysUserNoticeMapper userNoticeMapper;
    private final SysUserMapper userMapper;

    @Override
    public Page<SysNotice> page(Integer page, Integer pageSize, String title, Integer noticeType, Integer status) {
        Page<SysNotice> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(title)) {
            wrapper.like(SysNotice::getTitle, title);
        }
        if (noticeType != null) {
            wrapper.eq(SysNotice::getNoticeType, noticeType);
        }
        if (status != null) {
            wrapper.eq(SysNotice::getStatus, status);
        }
        
        wrapper.orderByDesc(SysNotice::getCreateTime);
        return noticeMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Page<SysNotice> getUserNotices(Long userId, Integer page, Integer pageSize, Integer isRead) {
        Page<SysNotice> pageParam = new Page<>(page, pageSize);
        return noticeMapper.selectUserNoticePage(pageParam, userId, isRead);
    }

    @Override
    public SysNotice getById(Long id) {
        return noticeMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysNotice notice) {
        notice.setCreateBy(StpUtil.getLoginIdAsLong());
        SysUser user = userMapper.selectById(notice.getCreateBy());
        if (user != null) {
            notice.setCreateName(user.getNickname());
        }
        notice.setCreateTime(LocalDateTime.now());
        notice.setDeleted(0);
        noticeMapper.insert(notice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysNotice notice) {
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.updateById(notice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        noticeMapper.deleteById(id);
        // 删除关联的用户通知记录
        LambdaQueryWrapper<SysUserNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserNotice::getNoticeId, id);
        userNoticeMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        SysNotice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new RuntimeException("通知不存在");
        }
        
        // 更新状态为已发布
        notice.setStatus(1);
        noticeMapper.updateById(notice);
        
        // 为所有用户创建通知记录
        List<SysUser> users = userMapper.selectList(null);
        for (SysUser user : users) {
            SysUserNotice userNotice = new SysUserNotice();
            userNotice.setUserId(user.getId());
            userNotice.setNoticeId(id);
            userNotice.setIsRead(0);
            userNoticeMapper.insert(userNotice);
        }
        
        log.info("通知发布成功，ID: {}，推送用户数: {}", id, users.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long userId, Long noticeId) {
        UpdateWrapper<SysUserNotice> wrapper = new UpdateWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("notice_id", noticeId);
        wrapper.set("is_read", 1);
        wrapper.set("read_time", LocalDateTime.now());
        int updated = userNoticeMapper.update(null, wrapper);
        if (updated == 0) {
            SysUserNotice userNotice = new SysUserNotice();
            userNotice.setUserId(userId);
            userNotice.setNoticeId(noticeId);
            userNotice.setIsRead(1);
            userNotice.setReadTime(LocalDateTime.now());
            userNoticeMapper.insert(userNotice);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        UpdateWrapper<SysUserNotice> wrapper = new UpdateWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("is_read", 0);
        wrapper.set("is_read", 1);
        wrapper.set("read_time", LocalDateTime.now());
        userNoticeMapper.update(null, wrapper);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return userNoticeMapper.selectUnreadCount(userId);
    }
}
