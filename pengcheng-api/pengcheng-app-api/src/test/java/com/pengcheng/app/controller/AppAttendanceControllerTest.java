package com.pengcheng.app.controller;

import com.pengcheng.app.dto.AppClockDTO;
import com.pengcheng.app.dto.AppSignDTO;
import com.pengcheng.app.dto.SignResultVO;
import com.pengcheng.common.exception.BizErrorCode;
import com.pengcheng.common.result.Result;
import com.pengcheng.hr.attendance.mapper.AttendanceRecordMapper;
import com.pengcheng.hr.attendance.service.AttendanceService;
import com.pengcheng.realty.project.mapper.ProjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("AppAttendanceController")
class AppAttendanceControllerTest {

    private final AttendanceService attendanceService = mock(AttendanceService.class);
    private final AttendanceRecordMapper attendanceRecordMapper = mock(AttendanceRecordMapper.class);
    private final ProjectMapper projectMapper = mock(ProjectMapper.class);

    private final AppAttendanceController controller = new AppAttendanceController(
            attendanceService,
            attendanceRecordMapper,
            projectMapper
    );

    @Test
    @DisplayName("clock: 缺少打卡类型时返回 400")
    void clockRejectsMissingTypeBeforeLoginLookup() {
        Result<Void> result = controller.clock(AppClockDTO.builder().build());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("打卡类型不能为空");
        verifyNoInteractions(attendanceService);
    }

    @Test
    @DisplayName("clock: 非法打卡类型不能被默认为上班打卡")
    void clockRejectsUnsupportedTypeBeforeLoginLookup() {
        Result<Void> result = controller.clock(AppClockDTO.builder().type("break").build());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("无效的打卡类型");
        verifyNoInteractions(attendanceService);
    }

    @Test
    @DisplayName("sign: 空签到二维码返回 400")
    void signRejectsBlankProjectCodeBeforeLoginLookup() {
        Result<SignResultVO> result = controller.sign(AppSignDTO.builder().projectCode(" ").build());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("无效的签到二维码");
        verifyNoInteractions(projectMapper, attendanceService);
    }

    @Test
    @DisplayName("sign: 非数字签到二维码返回 400")
    void signRejectsMalformedProjectCodeBeforeLoginLookup() {
        Result<SignResultVO> result = controller.sign(AppSignDTO.builder().projectCode("project-a").build());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("无效的签到二维码");
        verifyNoInteractions(projectMapper, attendanceService);
    }
}
