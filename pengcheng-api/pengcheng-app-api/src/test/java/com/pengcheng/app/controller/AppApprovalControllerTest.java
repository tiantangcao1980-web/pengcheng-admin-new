package com.pengcheng.app.controller;

import com.pengcheng.app.dto.AppApproveDTO;
import com.pengcheng.app.dto.ApprovalDetailVO;
import com.pengcheng.common.exception.BizErrorCode;
import com.pengcheng.common.result.Result;
import com.pengcheng.hr.attendance.entity.LeaveRequest;
import com.pengcheng.hr.attendance.mapper.CompensateRequestMapper;
import com.pengcheng.hr.attendance.mapper.LeaveRequestMapper;
import com.pengcheng.realty.commission.entity.Commission;
import com.pengcheng.realty.commission.mapper.CommissionMapper;
import com.pengcheng.realty.commission.service.CommissionService;
import com.pengcheng.realty.payment.mapper.PaymentRequestMapper;
import com.pengcheng.realty.payment.service.PaymentService;
import com.pengcheng.system.service.SysUserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("AppApprovalController")
class AppApprovalControllerTest {

    private final LeaveRequestMapper leaveRequestMapper = mock(LeaveRequestMapper.class);
    private final CompensateRequestMapper compensateRequestMapper = mock(CompensateRequestMapper.class);
    private final PaymentRequestMapper paymentRequestMapper = mock(PaymentRequestMapper.class);
    private final PaymentService paymentService = mock(PaymentService.class);
    private final CommissionMapper commissionMapper = mock(CommissionMapper.class);
    private final CommissionService commissionService = mock(CommissionService.class);
    private final SysUserService userService = mock(SysUserService.class);

    private final AppApprovalController controller = new AppApprovalController(
            leaveRequestMapper,
            compensateRequestMapper,
            paymentRequestMapper,
            paymentService,
            commissionMapper,
            commissionService,
            userService
    );

    @Test
    @DisplayName("approve: 审批结果不能为空")
    void approveRejectsMissingResult() {
        Result<Void> result = controller.approve(1L, AppApproveDTO.builder().type("leave").build());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("审批结果不能为空");
    }

    @Test
    @DisplayName("detail: 请假原始状态映射为移动端统一审批状态")
    void detailMapsLeaveStatusToUnifiedStatus() {
        LeaveRequest leave = LeaveRequest.builder()
                .userId(9L)
                .leaveType(1)
                .startTime(LocalDateTime.of(2026, 5, 1, 9, 0))
                .endTime(LocalDateTime.of(2026, 5, 2, 18, 0))
                .status(2)
                .build();
        leave.setId(11L);
        leave.setCreateTime(LocalDateTime.of(2026, 4, 30, 10, 0));
        when(leaveRequestMapper.selectById(11L)).thenReturn(leave);

        Result<ApprovalDetailVO> result = controller.detail(11L, "leave");

        assertThat(result.getData().getStatus()).isEqualTo(AppApprovalController.DETAIL_STATUS_APPROVED);
    }

    @Test
    @DisplayName("detail: 佣金审核状态映射为移动端统一审批状态")
    void detailMapsCommissionStatusToUnifiedStatus() {
        Commission commission = new Commission();
        commission.setId(22L);
        commission.setCreateBy(9L);
        commission.setAuditStatus(CommissionService.AUDIT_STATUS_REJECTED);
        commission.setCreateTime(LocalDateTime.of(2026, 4, 30, 10, 0));
        when(commissionMapper.selectById(22L)).thenReturn(commission);

        Result<ApprovalDetailVO> result = controller.detail(22L, "commission");

        assertThat(result.getData().getStatus()).isEqualTo(AppApprovalController.DETAIL_STATUS_REJECTED);
    }

    @Test
    @DisplayName("approve: 请假审批写入原始请假状态")
    void approveLeaveWritesRawLeaveStatus() {
        LeaveRequest leave = LeaveRequest.builder().status(1).build();
        leave.setId(33L);
        when(leaveRequestMapper.selectById(33L)).thenReturn(leave);

        Result<Void> result = controller.approve(33L, AppApproveDTO.builder()
                .type("leave")
                .approved(true)
                .build());

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(leave.getStatus()).isEqualTo(2);
        verify(leaveRequestMapper).updateById(leave);
    }
}
