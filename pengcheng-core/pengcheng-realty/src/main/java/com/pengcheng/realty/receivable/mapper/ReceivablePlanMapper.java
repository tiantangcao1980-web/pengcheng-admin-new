package com.pengcheng.realty.receivable.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.pengcheng.common.annotation.DataScope;
import com.pengcheng.realty.receivable.entity.ReceivablePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReceivablePlanMapper extends BaseMapper<ReceivablePlan> {

    /**
     * 分页查询回款计划（带房产业务数据权限过滤）。
     * <p>
     * 回款计划通过 deal_id 关联 customer_deal，再由拦截器按客户/项目/联盟商规则过滤。
     */
    @Select("SELECT * FROM receivable_plan ${ew.customSqlSegment}")
    @DataScope(dealAlias = "deal_id")
    IPage<ReceivablePlan> selectPageWithScope(IPage<ReceivablePlan> page,
                                              @Param(Constants.WRAPPER) Wrapper<ReceivablePlan> queryWrapper);
}
