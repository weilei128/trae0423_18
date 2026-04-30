package com.hr.recruitment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.recruitment.common.PageResult;
import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Screening;
import com.hr.recruitment.service.ScreeningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/screening")
public class ScreeningController {

    @Autowired
    private ScreeningService screeningService;

    @GetMapping("/page")
    public Result<PageResult<Screening>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Screening screening) {
        Page<Screening> page = new Page<>(current, size);
        Page<Screening> result = screeningService.queryPage(page, screening);
        PageResult<Screening> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result<List<Screening>> list() {
        List<Screening> list = screeningService.list();
        return Result.success(list);
    }

    @GetMapping("/resume/{resumeId}")
    public Result<List<Screening>> getByResumeId(@PathVariable Long resumeId) {
        List<Screening> list = screeningService.getByResumeId(resumeId);
        return Result.success(list);
    }

    @GetMapping("/position/{positionId}")
    public Result<List<Screening>> getByPositionId(@PathVariable Long positionId) {
        List<Screening> list = screeningService.getByPositionId(positionId);
        return Result.success(list);
    }

    @GetMapping("/status/{status}")
    public Result<List<Screening>> getByStatus(@PathVariable String status) {
        List<Screening> list = screeningService.getByStatus(status);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Screening> getById(@PathVariable Long id) {
        Screening screening = screeningService.getById(id);
        return Result.success(screening);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = screeningService.getScreeningStats();
        return Result.success(stats);
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody Screening screening) {
        boolean result = screeningService.createScreening(screening);
        return result ? Result.success(result) : Result.error("创建失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Screening screening) {
        boolean result = screeningService.updateById(screening);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/hr-evaluation/{id}")
    public Result<Boolean> updateHrEvaluation(@PathVariable Long id, @RequestBody Screening screening) {
        boolean result = screeningService.updateHrEvaluation(id, screening);
        return result ? Result.success(result) : Result.error("更新HR评估失败");
    }

    @PutMapping("/technical-evaluation/{id}")
    public Result<Boolean> updateTechnicalEvaluation(@PathVariable Long id, @RequestBody Screening screening) {
        boolean result = screeningService.updateTechnicalEvaluation(id, screening);
        return result ? Result.success(result) : Result.error("更新技术评估失败");
    }

    @PutMapping("/manager-evaluation/{id}")
    public Result<Boolean> updateManagerEvaluation(@PathVariable Long id, @RequestBody Screening screening) {
        boolean result = screeningService.updateManagerEvaluation(id, screening);
        return result ? Result.success(result) : Result.error("更新经理评估失败");
    }

    @PutMapping("/schedule-interview/{id}")
    public Result<Boolean> scheduleInterview(@PathVariable Long id, @RequestBody Screening screening) {
        boolean result = screeningService.scheduleInterview(id, screening);
        return result ? Result.success(result) : Result.error("安排面试失败");
    }

    @PutMapping("/pass/{id}")
    public Result<Boolean> pass(@PathVariable Long id) {
        boolean result = screeningService.passScreening(id);
        return result ? Result.success(result) : Result.error("通过失败");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id) {
        boolean result = screeningService.rejectScreening(id);
        return result ? Result.success(result) : Result.error("拒绝失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = screeningService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
