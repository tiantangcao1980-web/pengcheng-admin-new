package com.pengcheng.message.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pengcheng.message.entity.SysNotice;
import com.pengcheng.message.entity.SysUserNotice;
import com.pengcheng.message.mapper.SysNoticeMapper;
import com.pengcheng.message.mapper.SysUserNoticeMapper;
import com.pengcheng.system.mapper.SysUserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("SysNoticeServiceImpl")
class SysNoticeServiceImplTest {

    private final SysNoticeMapper noticeMapper = mock(SysNoticeMapper.class);
    private final SysUserNoticeMapper userNoticeMapper = mock(SysUserNoticeMapper.class);
    private final SysUserMapper userMapper = mock(SysUserMapper.class);
    private final SysNoticeServiceImpl service = new SysNoticeServiceImpl(
            noticeMapper,
            userNoticeMapper,
            userMapper
    );

    @Test
    @DisplayName("getUserNotices: 使用用户维度的已读状态分页查询")
    void getUserNoticesUsesUserScopedReadStatePage() {
        Page<SysNotice> page = new Page<>(1, 5);
        SysNotice unread = new SysNotice();
        unread.setId(1001L);
        unread.setReadFlag(false);
        unread.setReadStatus(0);
        page.setRecords(List.of(unread));
        when(noticeMapper.selectUserNoticePage(any(Page.class), eq(9L), eq(0))).thenReturn(page);

        Page<SysNotice> result = service.getUserNotices(9L, 1, 5, 0);

        assertThat(result.getRecords()).containsExactly(unread);
        assertThat(result.getRecords().get(0).getReadFlag()).isFalse();
        assertThat(result.getRecords().get(0).getReadStatus()).isZero();
        verify(noticeMapper).selectUserNoticePage(any(Page.class), eq(9L), eq(0));
    }

    @Test
    @DisplayName("markAsRead: 缺少用户通知关联记录时补写已读记录")
    void markAsReadInsertsMissingUserNoticeRelation() {
        when(userNoticeMapper.update(eq(null), any())).thenReturn(0);

        service.markAsRead(9L, 1001L);

        ArgumentCaptor<SysUserNotice> captor = ArgumentCaptor.forClass(SysUserNotice.class);
        verify(userNoticeMapper).insert(captor.capture());
        SysUserNotice inserted = captor.getValue();
        assertThat(inserted.getUserId()).isEqualTo(9L);
        assertThat(inserted.getNoticeId()).isEqualTo(1001L);
        assertThat(inserted.getIsRead()).isEqualTo(1);
        assertThat(inserted.getReadTime()).isNotNull();
    }
}
