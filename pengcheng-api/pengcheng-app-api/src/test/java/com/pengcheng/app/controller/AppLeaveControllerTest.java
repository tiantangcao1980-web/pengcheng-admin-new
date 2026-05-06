package com.pengcheng.app.controller;

import com.pengcheng.common.exception.BizErrorCode;
import com.pengcheng.common.result.PageResult;
import com.pengcheng.common.result.Result;
import com.pengcheng.app.dto.LeaveRecordVO;
import com.pengcheng.hr.attendance.mapper.CompensateRequestMapper;
import com.pengcheng.hr.attendance.mapper.LeaveRequestMapper;
import com.pengcheng.hr.attendance.service.AttendanceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("AppLeaveController")
class AppLeaveControllerTest {

    private final AttendanceService attendanceService = mock(AttendanceService.class);
    private final LeaveRequestMapper leaveRequestMapper = mock(LeaveRequestMapper.class);
    private final CompensateRequestMapper compensateRequestMapper = mock(CompensateRequestMapper.class);

    private final AppLeaveController controller = new AppLeaveController(
            attendanceService,
            leaveRequestMapper,
            compensateRequestMapper
    );

    @Test
    @DisplayName("apply: 空请假申请返回 400 且不触发服务")
    void applyRejectsNullBodyBeforeLoginLookup() {
        Result<Long> result = controller.apply(null);

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("请假申请不能为空");
        verifyNoInteractions(attendanceService);
    }

    @Test
    @DisplayName("compensate: 空调休申请返回 400 且不触发服务")
    void compensateRejectsNullBodyBeforeLoginLookup() {
        Result<Long> result = controller.compensate(null);

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("调休申请不能为空");
        verifyNoInteractions(attendanceService);
    }

    @Test
    @DisplayName("list: 非法申请类型返回 400 且不查询 Mapper")
    void listRejectsUnsupportedTypeBeforeLoginLookup() {
        Result<PageResult<LeaveRecordVO>> result = controller.list("expense", null, 1L, 10L);

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("申请类型无效");
        verifyNoInteractions(leaveRequestMapper, compensateRequestMapper);
    }

    @Test
    @DisplayName("list: 非法分页参数返回 400 且不查询 Mapper")
    void listRejectsInvalidPaginationBeforeLoginLookup() {
        Result<PageResult<LeaveRecordVO>> result = controller.list("leave", null, 0L, 10L);

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("分页参数无效");
        verifyNoInteractions(leaveRequestMapper, compensateRequestMapper);
    }
}
