package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Department;
import com.hr.recruitment.mapper.DepartmentMapper;
import com.hr.recruitment.service.DepartmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Override
    public List<Department> getTree() {
        return list(new LambdaQueryWrapper<Department>()
                .orderByAsc(Department::getSortOrder)
                .orderByAsc(Department::getCreateTime));
    }

    @Override
    public List<Department> getByParentId(Long parentId) {
        return list(new LambdaQueryWrapper<Department>()
                .eq(Department::getParentId, parentId)
                .orderByAsc(Department::getSortOrder));
    }

    @Override
    public boolean hasChildren(Long id) {
        return count(new LambdaQueryWrapper<Department>()
                .eq(Department::getParentId, id)) > 0;
    }

    @Override
    public boolean checkDeptNameUnique(Department department) {
        Long deptId = department.getId() == null ? -1L : department.getId();
        Department info = getOne(new LambdaQueryWrapper<Department>()
                .eq(Department::getDeptName, department.getDeptName())
                .eq(Department::getParentId, department.getParentId()));
        if (info != null && !info.getId().equals(deptId)) {
            return false;
        }
        return true;
    }
}
