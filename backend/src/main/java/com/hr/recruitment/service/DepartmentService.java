package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Department;

import java.util.List;

public interface DepartmentService extends IService<Department> {

    List<Department> getTree();

    List<Department> getByParentId(Long parentId);

    boolean hasChildren(Long id);

    boolean checkDeptNameUnique(Department department);
}
