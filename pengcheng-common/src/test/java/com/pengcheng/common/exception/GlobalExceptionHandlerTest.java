package com.pengcheng.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.pengcheng.common.result.Result;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Set;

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
    @DisplayName("BusinessException 支持自定义错误码")
    void businessExceptionSupportsCustomCode() {
        Result<Void> result = handler.handleBusinessException(new BusinessException(40010, "邀请码无效"));

        assertThat(result.getCode()).isEqualTo(40010);
        assertThat(result.getMessage()).isEqualTo("邀请码无效");
    }

    @Test
    @DisplayName("IllegalStateException 映射为 400")
    void illegalStateExceptionUsesBadRequestCode() {
        Result<Void> result = handler.handleIllegalStateException(new IllegalStateException("state"));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("state");
    }

    @Test
    @DisplayName("IllegalArgumentException 映射为 400 并兜底默认消息")
    void illegalArgumentExceptionUsesBadRequestFallback() {
        Result<Void> result = handler.handleIllegalArgumentException(new IllegalArgumentException(" "));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo(BizErrorCode.BAD_REQUEST.getDefaultMessage());
    }

    @Test
    @DisplayName("NotLoginException 映射为 401")
    void notLoginExceptionUsesUnauthorizedCode() {
        Result<Void> result = handler.handleNotLoginException(
                new NotLoginException("not_login", "abc", "kicked-out"));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.UNAUTHORIZED.getCode());
    }

    @Test
    @DisplayName("NotPermissionException 映射为 403")
    void notPermissionExceptionUsesForbiddenCode() {
        Result<Void> result = handler.handleNotPermissionException(new NotPermissionException("system:doc:create"));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.FORBIDDEN.getCode());
    }

    @Test
    @DisplayName("NotRoleException 映射为 403")
    void notRoleExceptionUsesForbiddenCode() {
        Result<Void> result = handler.handleNotRoleException(new NotRoleException("admin"));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.FORBIDDEN.getCode());
    }

    @Test
    @DisplayName("MethodArgumentNotValidException 返回字段错误消息")
    void methodArgumentNotValidReturnsFieldErrorMessage() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "form");
        bindingResult.addError(new FieldError("form", "phone", "请输入正确的手机号"));
        Method method = SampleTarget.class.getDeclaredMethod("noop");
        org.springframework.core.MethodParameter methodParameter = new org.springframework.core.MethodParameter(method, -1);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, bindingResult);

        Result<Void> result = handler.handleValidException(ex);

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo("请输入正确的手机号");
    }

    @Test
    @DisplayName("ConstraintViolationException 汇总校验消息")
    void constraintViolationExceptionJoinsMessages() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Set<ConstraintViolation<SampleForm>> violations = validator.validate(new SampleForm());

        Result<Void> result = handler.handleConstraintViolationException(new ConstraintViolationException(violations));

        assertThat(violations).isNotEmpty();
        assertThat(result.getCode()).isEqualTo(BizErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isNotBlank();
    }

    @Test
    @DisplayName("RuntimeException 映射为业务错误并兜底默认消息")
    void runtimeExceptionUsesBusinessErrorFallback() {
        Result<Void> result = handler.handleRuntimeException(new RuntimeException());

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BUSINESS_ERROR.getCode());
        assertThat(result.getMessage()).isEqualTo(BizErrorCode.BUSINESS_ERROR.getDefaultMessage());
    }

    @Test
    @DisplayName("RuntimeException 保留异常消息")
    void runtimeExceptionKeepsMessage() {
        Result<Void> result = handler.handleRuntimeException(new RuntimeException("boom"));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.BUSINESS_ERROR.getCode());
        assertThat(result.getMessage()).isEqualTo("boom");
    }

    @Test
    @DisplayName("兜底 Exception 映射为 500")
    void genericExceptionUsesInternalErrorCode() {
        Result<Void> result = handler.handleException(new Exception("kaboom"));

        assertThat(result.getCode()).isEqualTo(BizErrorCode.INTERNAL_ERROR.getCode());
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

    static class SampleTarget {
        void noop() {
        }
    }

    static class SampleForm {
        @NotNull
        @NotBlank(message = "用户名必填")
        public String username;
    }
}
