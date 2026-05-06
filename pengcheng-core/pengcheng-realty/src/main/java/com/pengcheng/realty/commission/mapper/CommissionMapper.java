package com.pengcheng.realty.commission.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.pengcheng.common.annotation.DataScope;
import com.pengcheng.realty.commission.entity.Commission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 佣金主表 Mapper 接口
 */
@Mapper
public interface CommissionMapper extends BaseMapper<Commission> {

    /**
     * 分页查询佣金列表（带房产业务数据权限过滤）。
     * <p>
     * 佣金记录直接持有联盟商维度，先通过 alliance_id 覆盖渠道/联盟商负责人隔离。
     */
    @Select("SELECT * FROM commission ${ew.customSqlSegment}")
    @DataScope(allianceAlias = "alliance_id")
    IPage<Commission> selectPageWithScope(IPage<Commission> page,
                                          @Param(Constants.WRAPPER) Wrapper<Commission> queryWrapper);
}
