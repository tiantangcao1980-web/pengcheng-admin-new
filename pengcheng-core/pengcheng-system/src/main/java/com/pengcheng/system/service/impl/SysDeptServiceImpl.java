package com.pengcheng.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pengcheng.common.exception.BusinessException;
import com.pengcheng.system.entity.SysDept;
import com.pengcheng.system.mapper.SysDeptMapper;
import com.pengcheng.system.service.SysDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门服务实现
 */
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<SysDept> tree(String deptName, Integer status) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(deptName), SysDept::getDeptName, deptName)
                .eq(status != null, SysDept::getStatus, status)
                .orderByAsc(SysDept::getSort);
        List<SysDept> depts = this.list(wrapper);
        return buildTree(depts);
    }

    @Override
    public List<SysDept> listAll() {
        return this.list(new LambdaQueryWrapper<SysDept>().orderByAsc(SysDept::getSort));
    }

    @Override
    public void create(SysDept dept) {
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
            dept.setAncestors("0");
        } else if (dept.getParentId() > 0) {
            SysDept parent = this.getById(dept.getParentId());
            if (parent == null) {
                throw new BusinessException("父部门不存在");
            }
            dept.setAncestors(parent.getAncestors() + "," + dept.getParentId());
        }
        this.save(dept);
    }

    @Override
    public SysDept createCompanyRoot(String companyName, String leader, String phone, String email) {
        String normalizedCompanyName = normalizeText(companyName);
        if (!StringUtils.hasText(normalizedCompanyName)) {
            throw new BusinessException("企业名称不能为空");
        }
        if (normalizedCompanyName.length() > 50) {
            throw new BusinessException("企业名称不能超过50个字符");
        }
        long duplicateCount = this.count(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, 0L)
                .eq(SysDept::getDeptName, normalizedCompanyName));
        if (duplicateCount > 0) {
            throw new BusinessException("企业名称已存在");
        }

        SysDept companyRoot = new SysDept();
        companyRoot.setParentId(0L);
        companyRoot.setAncestors("0");
        companyRoot.setDeptName(normalizedCompanyName);
        companyRoot.setSort(0);
        companyRoot.setLeader(normalizeText(leader));
        companyRoot.setPhone(normalizeText(phone));
        companyRoot.setEmail(normalizeText(email));
        companyRoot.setStatus(1);
        this.save(companyRoot);
        return companyRoot;
    }

    @Override
    public void update(SysDept dept) {
        SysDept existDept = this.getById(dept.getId());
        if (existDept == null) {
            throw new BusinessException("部门不存在");
        }
        if (dept.getParentId() != null && dept.getParentId().equals(dept.getId())) {
            throw new BusinessException("上级部门不能选择自己");
        }
        // 更新祖级列表
        if (dept.getParentId() != null && !dept.getParentId().equals(existDept.getParentId())) {
            if (dept.getParentId() == 0) {
                dept.setAncestors("0");
            } else {
                SysDept parent = this.getById(dept.getParentId());
                if (parent == null) {
                    throw new BusinessException("父部门不存在");
                }
                dept.setAncestors(parent.getAncestors() + "," + dept.getParentId());
            }
        }
        this.updateById(dept);
    }

    @Override
    public void delete(Long id) {
        // 检查是否有子部门
        long count = this.count(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, id));
        if (count > 0) {
            throw new BusinessException("存在子部门，无法删除");
        }
        this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Long id, Long parentId, Integer sort) {
        SysDept dept = this.getById(id);
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }
        if (id.equals(parentId)) {
            throw new BusinessException("上级部门不能选择自己");
        }

        // 修改父ID和排序
        dept.setParentId(parentId);
        if (sort != null) {
            dept.setSort(sort);
        }
        
        // 更新祖级列表
        if (parentId == 0) {
            dept.setAncestors("0");
        } else {
            SysDept parent = this.getById(parentId);
            if (parent == null) {
                throw new BusinessException("父部门不存在");
            }
            dept.setAncestors(parent.getAncestors() + "," + parentId);
        }
        
        // 显式更新，确保字段变更被持久化
        this.updateById(dept);
        
        // 递归更新子部门的 ancestors
        updateChildAncestors(dept);
    }

    /**
     * 递归更新子部门的祖级列表
     */
    private void updateChildAncestors(SysDept parentDept) {
        List<SysDept> children = this.list(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, parentDept.getId()));
        for (SysDept child : children) {
            child.setAncestors(parentDept.getAncestors() + "," + parentDept.getId());
            this.updateById(child);
            updateChildAncestors(child);
        }
    }

    /**
     * 构建部门树
     */
    private List<SysDept> buildTree(List<SysDept> depts) {
        List<SysDept> tree = new ArrayList<>();
        for (SysDept dept : depts) {
            if (dept.getParentId() == null || dept.getParentId() == 0) {
                dept.setChildren(getChildren(dept.getId(), depts));
                tree.add(dept);
            }
        }
        return tree;
    }

    /**
     * 递归获取子部门
     */
    private List<SysDept> getChildren(Long parentId, List<SysDept> depts) {
        List<SysDept> children = new ArrayList<>();
        for (SysDept dept : depts) {
            if (parentId.equals(dept.getParentId())) {
                dept.setChildren(getChildren(dept.getId(), depts));
                children.add(dept);
            }
        }
        return children.isEmpty() ? null : children;
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
