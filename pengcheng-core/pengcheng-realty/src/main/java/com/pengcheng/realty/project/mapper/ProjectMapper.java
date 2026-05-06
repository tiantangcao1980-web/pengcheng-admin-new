package com.pengcheng.realty.project.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.pengcheng.common.annotation.DataScope;
import com.pengcheng.realty.project.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 代理项目 Mapper 接口
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 分页查询项目列表（带房产业务数据权限过滤）。
     * <p>
     * 项目列表使用 contact_person 直接匹配驻场负责人；渠道/联盟商负责人没有项目直接维度时按拦截器规则拒绝访问。
     */
    @Select("SELECT * FROM project ${ew.customSqlSegment}")
    @DataScope(projectContactAlias = "contact_person")
    IPage<Project> selectPageWithScope(IPage<Project> page,
                                       @Param(Constants.WRAPPER) Wrapper<Project> queryWrapper);
}
