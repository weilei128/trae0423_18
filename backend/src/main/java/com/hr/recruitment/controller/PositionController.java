package com.hr.recruitment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.recruitment.common.PageResult;
import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Position;
import com.hr.recruitment.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/position")
public class PositionController {

    @Autowired
    private PositionService positionService;

    @GetMapping("/page")
    public Result<PageResult<Position>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Position position) {
        Page<Position> page = new Page<>(current, size);
        Page<Position> result = positionService.queryPage(page, position);
        PageResult<Position> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result<List<Position>> list() {
        List<Position> list = positionService.list();
        return Result.success(list);
    }

    @GetMapping("/active")
    public Result<List<Position>> getActivePositions() {
        List<Position> list = positionService.getActivePositions();
        return Result.success(list);
    }

    @GetMapping("/dept/{deptId}")
    public Result<List<Position>> getByDeptId(@PathVariable Long deptId) {
        List<Position> list = positionService.getByDeptId(deptId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Position> getById(@PathVariable Long id) {
        Position position = positionService.getById(id);
        return Result.success(position);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = positionService.getPositionStats();
        return Result.success(stats);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Position position) {
        if (!positionService.checkPositionCodeUnique(position)) {
            return Result.error("职位编码已存在");
        }
        boolean result = positionService.publishPosition(position);
        return result ? Result.success(result) : Result.error("发布失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Position position) {
        if (!positionService.checkPositionCodeUnique(position)) {
            return Result.error("职位编码已存在");
        }
        boolean result = positionService.editPosition(position);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/close/{id}")
    public Result<Boolean> close(@PathVariable Long id) {
        boolean result = positionService.closePosition(id);
        return result ? Result.success(result) : Result.error("关闭失败");
    }

    @PutMapping("/reopen/{id}")
    public Result<Boolean> reopen(@PathVariable Long id) {
        boolean result = positionService.reopenPosition(id);
        return result ? Result.success(result) : Result.error("重新发布失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = positionService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
