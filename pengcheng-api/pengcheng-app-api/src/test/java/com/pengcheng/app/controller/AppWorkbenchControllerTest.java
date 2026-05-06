package com.pengcheng.app.controller;

import com.pengcheng.app.dto.WorkbenchVO;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class AppWorkbenchControllerTest {

    private final AppWorkbenchController controller = new AppWorkbenchController(
            null,
            null,
            null,
            null,
            null,
            null,
            null
    );

    @Test
    void quickEntriesPointToRegisteredMobilePages() {
        Set<String> paths = controller.buildQuickEntries().stream()
                .map(WorkbenchVO.QuickEntry::getPath)
                .collect(Collectors.toSet());

        assertThat(paths).contains(
                "/pages/customer/report",
                "/pages/customer/list",
                "/pages/customer/detail?action=visit",
                "/pages/attendance/clock",
                "/pages/attendance/sign",
                "/pages/apply/list",
                "/pages/approval/list",
                "/pages/ai/chat"
        );
        assertThat(paths).doesNotContain("/pages/customer/visit");
    }
}
