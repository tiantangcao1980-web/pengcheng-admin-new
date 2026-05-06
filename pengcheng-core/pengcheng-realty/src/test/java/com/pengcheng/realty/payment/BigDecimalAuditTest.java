package com.pengcheng.realty.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 金钱字段类型一致性审计。
 */
@DisplayName("BigDecimal audit — 仓库金额字段类型一致性")
class BigDecimalAuditTest {

    /** 命中 "Double amount" / "float amount" / "Double money" 等可疑签名。 */
    private static final Pattern SUSPICIOUS = Pattern.compile(
            "\\b(Double|Float|float)\\s+(amount|money|fee|total|cost|price|payable|receivable)\\b");

    /** "0.01" 这种容差硬编码检测。 */
    private static final Pattern HARDCODED_TOLERANCE = Pattern.compile(
            "new\\s+BigDecimal\\(\\s*\"0\\.01\"\\s*\\)");

    /** 金额相关源文件根目录（相对于 module 工作目录）。 */
    private static final List<String> SCAN_ROOTS = List.of(
            "src/main/java/com/pengcheng/realty/payment",
            "src/main/java/com/pengcheng/realty/commission",
            "src/main/java/com/pengcheng/realty/receivable",
            "../../pengcheng-infra/pengcheng-pay/src/main/java/com/pengcheng/pay"
    );

    @Test
    @DisplayName("金额字段不应使用 Double/float 类型")
    void noDoubleAmountFields() throws IOException {
        StringBuilder violations = new StringBuilder();
        for (String root : SCAN_ROOTS) {
            Path rootPath = resolveScanRoot(root);
            if (rootPath == null) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(rootPath)) {
                walk.filter(path -> path.toString().endsWith(".java"))
                        .forEach(path -> scanFile(path, violations));
            }
        }
        assertThat(violations.toString())
                .as("发现金额字段使用 Double/float 类型")
                .isEmpty();
    }

    @Test
    @DisplayName("PaymentService 不应直接硬编码 0.01 容差")
    void noHardcodedToleranceInPaymentService() throws IOException {
        Path path = resolveScanRoot("src/main/java/com/pengcheng/realty/payment/service/PaymentService.java");
        if (path == null) {
            return;
        }
        String text = Files.readString(path);

        assertThat(HARDCODED_TOLERANCE.matcher(text).find())
                .as("PaymentService 不应保留 new BigDecimal(\"0.01\") 硬编码容差")
                .isFalse();
        assertThat(text)
                .as("PaymentService 应注入 PayProperties.toleranceAmount")
                .contains("toleranceAmount");
    }

    private void scanFile(Path file, StringBuilder violations) {
        try {
            List<String> lines = Files.readAllLines(file);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                String trimmed = line.trim();
                if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                    continue;
                }
                if (SUSPICIOUS.matcher(line).find()) {
                    violations.append(file.getFileName())
                            .append(":")
                            .append(i + 1)
                            .append(" -> ")
                            .append(trimmed)
                            .append('\n');
                }
            }
        } catch (IOException ignored) {
        }
    }

    private Path resolveScanRoot(String relative) {
        Path path = Paths.get(relative).toAbsolutePath().normalize();
        return Files.exists(path) ? path : null;
    }
}
