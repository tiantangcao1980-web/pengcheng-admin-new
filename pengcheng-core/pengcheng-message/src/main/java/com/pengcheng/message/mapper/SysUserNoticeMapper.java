package com.pengcheng.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pengcheng.message.entity.SysUserNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户通知关联 Mapper
 */
@Mapper
public interface SysUserNoticeMapper extends BaseMapper<SysUserNotice> {

    /**
     * 获取用户未读通知数量
     */
    @Select("""
            SELECT COUNT(*)
            FROM sys_notice n
            LEFT JOIN sys_user_notice un
                ON un.notice_id = n.id
                AND un.user_id = #{userId}
            WHERE n.status = 1
                AND n.deleted = 0
                AND COALESCE(un.is_read, 0) = 0
            """)
    int selectUnreadCount(@Param("userId") Long userId);
}
