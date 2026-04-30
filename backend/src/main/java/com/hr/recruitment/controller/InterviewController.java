package com.hr.recruitment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.recruitment.common.PageResult;
import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Interview;
import com.hr.recruitment.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @GetMapping("/page")
    public Result<PageResult<Interview>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Interview interview) {
        Page<Interview> page = new Page<>(current, size);
        Page<Interview> result = interviewService.queryPage(page, interview);
        PageResult<Interview> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result<List<Interview>> list() {
        List<Interview> list = interviewService.list();
        return Result.success(list);
    }

    @GetMapping("/screening/{screeningId}")
    public Result<List<Interview>> getByScreeningId(@PathVariable Long screeningId) {
        List<Interview> list = interviewService.getByScreeningId(screeningId);
        return Result.success(list);
    }

    @GetMapping("/resume/{resumeId}")
    public Result<List<Interview>> getByResumeId(@PathVariable Long resumeId) {
        List<Interview> list = interviewService.getByResumeId(resumeId);
        return Result.success(list);
    }

    @GetMapping("/position/{positionId}")
    public Result<List<Interview>> getByPositionId(@PathVariable Long positionId) {
        List<Interview> list = interviewService.getByPositionId(positionId);
        return Result.success(list);
    }

    @GetMapping("/interviewer/{interviewer}")
    public Result<List<Interview>> getByInterviewer(@PathVariable String interviewer) {
        List<Interview> list = interviewService.getByInterviewer(interviewer);
        return Result.success(list);
    }

    @GetMapping("/status/{status}")
    public Result<List<Interview>> getByStatus(@PathVariable String status) {
        List<Interview> list = interviewService.getByStatus(status);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Interview> getById(@PathVariable Long id) {
        Interview interview = interviewService.getById(id);
        return Result.success(interview);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = interviewService.getInterviewStats();
        return Result.success(stats);
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody Interview interview) {
        boolean result = interviewService.createInterview(interview);
        return result ? Result.success(result) : Result.error("创建失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Interview interview) {
        boolean result = interviewService.updateById(interview);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/evaluation")
    public Result<Boolean> submitEvaluation(@RequestBody Interview interview) {
        boolean result = interviewService.submitEvaluation(interview);
        return result ? Result.success(result) : Result.error("提交评估失败");
    }

    @PutMapping("/pass/{id}")
    public Result<Boolean> pass(@PathVariable Long id) {
        boolean result = interviewService.passInterview(id);
        return result ? Result.success(result) : Result.error("通过失败");
    }

    @PutMapping("/fail/{id}")
    public Result<Boolean> fail(@PathVariable Long id) {
        boolean result = interviewService.failInterview(id);
        return result ? Result.success(result) : Result.error("不通过失败");
    }

    @PostMapping("/next-round/{id}")
    public Result<Boolean> scheduleNextRound(@PathVariable Long id, @RequestBody Interview nextInterview) {
        boolean result = interviewService.scheduleNextRound(id, nextInterview);
        return result ? Result.success(result) : Result.error("安排下一轮面试失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = interviewService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
