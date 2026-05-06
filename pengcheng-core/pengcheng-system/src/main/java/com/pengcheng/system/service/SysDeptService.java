package com.pengcheng.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pengcheng.system.entity.SysDept;

import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDeptService extends IService<SysDept> {

    /**
     * 查询部门树
     */
    List<SysDept> tree(String deptName, Integer status);

    /**
     * 获取部门列表
     */
    List<SysDept> listAll();

    /**
     * 创建部门
     */
    void create(SysDept dept);

    /**
     * 创建企业根部门
     */
    SysDept createCompanyRoot(String companyName, String leader, String phone, String email);

    /**
     * 更新部门
     */
    void update(SysDept dept);

    /**
     * 删除部门
     */
    void delete(Long id);

    /**
     * 移动部门
     */
    void move(Long id, Long parentId, Integer sort);
}
