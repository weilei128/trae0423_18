package com.hr.recruitment.controller;

import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Interviewer;
import com.hr.recruitment.service.InterviewerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviewer")
public class InterviewerController {

    @Autowired
    private InterviewerService interviewerService;

    @GetMapping("/list")
    public Result<List<Interviewer>> list() {
        List<Interviewer> list = interviewerService.list();
        return Result.success(list);
    }

    @GetMapping("/available")
    public Result<List<Interviewer>> getAvailable() {
        List<Interviewer> list = interviewerService.getAvailable();
        return Result.success(list);
    }

    @GetMapping("/dept/{deptId}")
    public Result<List<Interviewer>> getByDeptId(@PathVariable Long deptId) {
        List<Interviewer> list = interviewerService.getByDeptId(deptId);
        return Result.success(list);
    }

    @GetMapping("/type/{interviewType}")
    public Result<List<Interviewer>> getByInterviewType(@PathVariable String interviewType) {
        List<Interviewer> list = interviewerService.getByInterviewType(interviewType);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Interviewer> getById(@PathVariable Long id) {
        Interviewer interviewer = interviewerService.getById(id);
        return Result.success(interviewer);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Interviewer interviewer) {
        if (!interviewerService.checkNameUnique(interviewer)) {
            return Result.error("面试官已存在");
        }
        if (interviewer.getInterviewCount() == null) {
            interviewer.setInterviewCount(0);
        }
        if (interviewer.getAvailable() == null) {
            interviewer.setAvailable(1);
        }
        if (interviewer.getStatus() == null) {
            interviewer.setStatus("ACTIVE");
        }
        boolean result = interviewerService.save(interviewer);
        return result ? Result.success(result) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Interviewer interviewer) {
        if (!interviewerService.checkNameUnique(interviewer)) {
            return Result.error("面试官已存在");
        }
        boolean result = interviewerService.updateById(interviewer);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = interviewerService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
