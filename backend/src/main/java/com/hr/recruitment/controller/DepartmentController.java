package com.hr.recruitment.controller;

import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Department;
import com.hr.recruitment.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/tree")
    public Result<List<Department>> getTree() {
        List<Department> list = departmentService.getTree();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Department>> list() {
        List<Department> list = departmentService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        Department department = departmentService.getById(id);
        return Result.success(department);
    }

    @GetMapping("/parent/{parentId}")
    public Result<List<Department>> getByParentId(@PathVariable Long parentId) {
        List<Department> list = departmentService.getByParentId(parentId);
        return Result.success(list);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Department department) {
        if (!departmentService.checkDeptNameUnique(department)) {
            return Result.error("部门名称已存在");
        }
        boolean result = departmentService.save(department);
        return result ? Result.success(result) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Department department) {
        if (!departmentService.checkDeptNameUnique(department)) {
            return Result.error("部门名称已存在");
        }
        boolean result = departmentService.updateById(department);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (departmentService.hasChildren(id)) {
            return Result.error("存在子部门，不允许删除");
        }
        boolean result = departmentService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
