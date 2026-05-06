package com.pengcheng.realty.payment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.pengcheng.common.annotation.DataScope;
import com.pengcheng.realty.payment.entity.PaymentRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 付款申请 Mapper 接口
 */
@Mapper
public interface PaymentRequestMapper extends BaseMapper<PaymentRequest> {

    /**
     * 分页查询付款申请（带房产业务数据权限过滤）。
     * <p>
     * 付款申请目前只有直接联盟商维度；驻场角色未命中项目维度时按拦截器规则拒绝访问。
     */
    @Select("SELECT * FROM payment_request ${ew.customSqlSegment}")
    @DataScope(allianceAlias = "related_alliance_id")
    IPage<PaymentRequest> selectPageWithScope(IPage<PaymentRequest> page,
                                              @Param(Constants.WRAPPER) Wrapper<PaymentRequest> queryWrapper);
}
