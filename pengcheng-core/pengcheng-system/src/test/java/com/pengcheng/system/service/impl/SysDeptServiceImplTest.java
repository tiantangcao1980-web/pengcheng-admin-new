package com.pengcheng.system.service.impl;

import com.pengcheng.common.exception.BusinessException;
import com.pengcheng.system.entity.SysDept;
import com.pengcheng.system.mapper.SysDeptMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SysDeptServiceImpl")
class SysDeptServiceImplTest {

    @Mock
    private SysDeptMapper deptMapper;

    private SysDeptServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SysDeptServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", deptMapper);
    }

    @Test
    @DisplayName("createCompanyRoot: 创建企业根部门并归一化联系信息")
    void createCompanyRootCreatesRootDepartment() {
        when(deptMapper.selectCount(any())).thenReturn(0L);
        when(deptMapper.insert(any(SysDept.class))).thenAnswer(invocation -> {
            SysDept dept = invocation.getArgument(0);
            dept.setId(88L);
            return 1;
        });

        SysDept company = service.createCompanyRoot(
                "  朋诚科技  ",
                "  创始人  ",
                "  13800000000  ",
                "  founder@pengcheng.com  "
        );

        assertThat(company.getId()).isEqualTo(88L);
        assertThat(company.getParentId()).isZero();
        assertThat(company.getAncestors()).isEqualTo("0");
        assertThat(company.getDeptName()).isEqualTo("朋诚科技");
        assertThat(company.getSort()).isZero();
        assertThat(company.getLeader()).isEqualTo("创始人");
        assertThat(company.getPhone()).isEqualTo("13800000000");
        assertThat(company.getEmail()).isEqualTo("founder@pengcheng.com");
        assertThat(company.getStatus()).isEqualTo(1);

        ArgumentCaptor<SysDept> deptCaptor = ArgumentCaptor.forClass(SysDept.class);
        verify(deptMapper).insert(deptCaptor.capture());
        assertThat(deptCaptor.getValue()).isSameAs(company);
    }

    @Test
    @DisplayName("createCompanyRoot: 企业名称不能为空")
    void createCompanyRootRejectsBlankName() {
        assertThatThrownBy(() -> service.createCompanyRoot(" ", "leader", null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("企业名称");

        verify(deptMapper, never()).insert(any(SysDept.class));
    }

    @Test
    @DisplayName("createCompanyRoot: 企业名称在根部门下不能重复")
    void createCompanyRootRejectsDuplicateRootName() {
        when(deptMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> service.createCompanyRoot("朋诚科技", "leader", null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已存在");

        verify(deptMapper, never()).insert(any(SysDept.class));
    }
}
