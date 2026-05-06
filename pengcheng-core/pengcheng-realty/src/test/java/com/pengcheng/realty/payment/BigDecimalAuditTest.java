package com.pengcheng.realty.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("支付金额精度审计")
class BigDecimalAuditTest {

    private static final List<String> PAYMENT_FILES = List.of(
            "pengcheng-core/pengcheng-realty/src/main/java/com/pengcheng/realty/payment/service/PaymentService.java",
            "pengcheng-infra/pengcheng-pay/src/main/java/com/pengcheng/pay/AlipayService.java",
            "pengcheng-api/pengcheng-admin-api/src/main/java/com/pengcheng/admin/controller/pay/AlipayNotifyController.java",
            "pengcheng-api/pengcheng-admin-api/src/main/java/com/pengcheng/admin/controller/pay/WechatPayNotifyController.java"
    );

    @Test
    @DisplayName("支付金额入口不得使用浮点金额类型或浮点转换")
    void noFloatingPointAmountInputs() throws IOException {
        List<String> violations = new ArrayList<>();
        for (String relativePath : PAYMENT_FILES) {
            String source = Files.readString(repoRoot().resolve(relativePath));
            collectViolation(violations, relativePath, source, "Double amount");
            collectViolation(violations, relativePath, source, "private Double amount");
            collectViolation(violations, relativePath, source, "Double.parseDouble");
            collectViolation(violations, relativePath, source, "/ 100.0");
        }

        assertThat(violations)
                .as("支付金额必须使用 BigDecimal 或整数分，避免浮点精度误差")
                .isEmpty();
    }

    @Test
    @DisplayName("支付金额容差必须由配置控制")
    void noHardcodedToleranceInPaymentService() throws IOException {
        String source = Files.readString(repoRoot().resolve(PAYMENT_FILES.get(0)));

        assertThat(source)
                .as("PaymentService 不应保留 new BigDecimal(\"0.01\") 硬编码容差")
                .doesNotContain("new BigDecimal(\"0.01\")");
        assertThat(source)
                .as("PaymentService 应读取 pay.tolerance-amount 配置")
                .contains("pay.tolerance-amount");
    }

    private static void collectViolation(List<String> violations, String file, String source, String needle) {
        if (source.contains(needle)) {
            violations.add(file + " contains " + needle);
        }
    }

    private static Path repoRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.isDirectory(current.resolve("pengcheng-core"))
                    && Files.isDirectory(current.resolve("pengcheng-infra"))
                    && Files.isDirectory(current.resolve("pengcheng-api"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Cannot locate repository root");
    }
}
