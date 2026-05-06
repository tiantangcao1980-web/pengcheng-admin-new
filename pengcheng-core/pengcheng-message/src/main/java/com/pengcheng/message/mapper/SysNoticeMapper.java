package com.pengcheng.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pengcheng.common.annotation.DataScope;
import com.pengcheng.message.entity.SysNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统通知 Mapper
 *
 * <p>数据权限：通知的归属是 create_by（发布者）+ status=1 全员可见。挂 @DataScope 后
 * 列表 API 自动按"我发布的"过滤；管理后台审计场景（admin）不会被过滤。
 * 用户接收侧的通知关系另在 sys_user_notice 维护，不在此处过滤。
 */
@Mapper
public interface SysNoticeMapper extends BaseMapper<SysNotice> {

    /**
     * 查询当前用户可见通知，并带出用户维度的已读状态。
     */
    @Select("""
            <script>
            SELECT
                n.id,
                n.title,
                n.content,
                n.notice_type,
                n.status,
                n.create_by,
                n.create_name,
                n.create_time,
                n.update_time,
                n.deleted,
                CASE WHEN COALESCE(un.is_read, 0) = 1 THEN TRUE ELSE FALSE END AS read_flag,
                COALESCE(un.is_read, 0) AS read_status
            FROM sys_notice n
            LEFT JOIN sys_user_notice un
                ON un.notice_id = n.id
                AND un.user_id = #{userId}
            WHERE n.status = 1
                AND n.deleted = 0
            <if test="isRead != null">
                AND COALESCE(un.is_read, 0) = #{isRead}
            </if>
            ORDER BY n.create_time DESC
            </script>
            """)
    Page<SysNotice> selectUserNoticePage(Page<SysNotice> page,
                                         @Param("userId") Long userId,
                                         @Param("isRead") Integer isRead);

    @DataScope(userAlias = "create_by")
    @Select("SELECT * FROM sys_notice WHERE deleted = 0 ORDER BY create_time DESC LIMIT 200")
    List<SysNotice> listMine();
}
