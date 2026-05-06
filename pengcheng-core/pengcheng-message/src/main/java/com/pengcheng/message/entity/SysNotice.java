package com.pengcheng.message.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统通知表
 */
@Data
@TableName("sys_notice")
public class SysNotice implements Serializable {

    /**
     * 通知ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 通知类型（1通知 2公告）
     */
    private Integer noticeType;

    /**
     * 状态（0草稿 1发布）
     */
    private Integer status;

    /**
     * 创建者ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 创建者名称
     */
    private String createName;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标识
     */
    @TableLogic
    private Integer deleted;

    /**
     * 当前用户是否已读，仅用于用户通知列表返回。
     */
    @TableField(exist = false)
    private Boolean readFlag;

    /**
     * 当前用户读取状态：0未读 1已读，仅用于用户通知列表返回。
     */
    @TableField(exist = false)
    private Integer readStatus;
}
