package com.pengcheng.common.exception;

import com.pengcheng.common.result.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("BusinessException 保留业务错误码和消息")
    void businessExceptionPreservesCodeAndMessage() {
        Result<Void> result = handler.handleBusinessException(
                new BusinessException(BizErrorCode.FORBIDDEN, "缺少数据权限")
        );

        assertThat(result.getCode()).isEqualTo(BizErrorCode.FORBIDDEN.getCode());
        assertThat(result.getMessage()).isEqualTo("缺少数据权限");
    }

    @Test
    @DisplayName("IllegalArgumentException 映射为 400 并兜底默认消息")
    void illegalArgumentExceptionUsesBadRequestFallback() {
        Result<Void> result = handler.handleIllegalArgumentException(new IllegalArgumentException(" "));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo(BizErrorCode.BAD_REQUEST.getDefaultMessage());
    }

    @Test
    @DisplayName("RuntimeException 映射为业务错误并兜底默认消息")
    void runtimeExceptionUsesBusinessErrorFallback() {
        Result<Void> result = handler.handleRuntimeException(new RuntimeException());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BUSINESS_ERROR.getCode());
        assertThat(result.getMessage()).isEqualTo(BizErrorCode.BUSINESS_ERROR.getDefaultMessage());
    }

    @Test
    @DisplayName("Result.fail(String) 使用统一业务错误码")
    void resultFailStringUsesBusinessErrorCode() {
        Result<Void> result = Result.fail("操作失败");

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BUSINESS_ERROR.getCode());
        assertThat(result.getMessage()).isEqualTo("操作失败");
    }

    @Test
    @DisplayName("BizErrorCode 登记前端需要识别的基础错误码")
    void bizErrorCodeContainsFrontendDictionaryCodes() {
        assertThat(BizErrorCode.BAD_REQUEST.getCode()).isEqualTo(400);
        assertThat(BizErrorCode.UNAUTHORIZED.getCode()).isEqualTo(401);
        assertThat(BizErrorCode.FORBIDDEN.getCode()).isEqualTo(403);
        assertThat(BizErrorCode.CONFLICT.getCode()).isEqualTo(409);
        assertThat(BizErrorCode.BUSINESS_ERROR.getCode()).isEqualTo(500);
        assertThat(BizErrorCode.INTERNAL_ERROR.getCode()).isEqualTo(500);
    }
}
