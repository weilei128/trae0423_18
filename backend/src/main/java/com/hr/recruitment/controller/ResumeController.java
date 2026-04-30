package com.hr.recruitment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.recruitment.common.PageResult;
import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Resume;
import com.hr.recruitment.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @GetMapping("/page")
    public Result<PageResult<Resume>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Resume resume) {
        Page<Resume> page = new Page<>(current, size);
        Page<Resume> result = resumeService.queryPage(page, resume);
        PageResult<Resume> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result<List<Resume>> list() {
        List<Resume> list = resumeService.list();
        return Result.success(list);
    }

    @GetMapping("/position/{positionId}")
    public Result<List<Resume>> getByPositionId(@PathVariable Long positionId) {
        List<Resume> list = resumeService.getByPositionId(positionId);
        return Result.success(list);
    }

    @GetMapping("/status/{status}")
    public Result<List<Resume>> getByStatus(@PathVariable String status) {
        List<Resume> list = resumeService.getByStatus(status);
        return Result.success(list);
    }

    @GetMapping("/search")
    public Result<List<Resume>> search(@RequestParam String keyword) {
        List<Resume> list = resumeService.search(keyword);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Resume> getById(@PathVariable Long id) {
        Resume resume = resumeService.getById(id);
        return Result.success(resume);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = resumeService.getResumeStats();
        return Result.success(stats);
    }

    @GetMapping("/duplicate/check")
    public Result<Boolean> checkDuplicate(Resume resume) {
        boolean duplicate = resumeService.checkDuplicate(resume);
        return Result.success(duplicate);
    }

    @GetMapping("/duplicate/find")
    public Result<List<Resume>> findDuplicates(Resume resume) {
        List<Resume> duplicates = resumeService.findDuplicates(resume);
        return Result.success(duplicates);
    }

    @PostMapping
    public Result<Boolean> submit(@RequestBody Resume resume) {
        boolean result = resumeService.submitResume(resume);
        return result ? Result.success(result) : Result.error("提交失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Resume resume) {
        boolean result = resumeService.updateById(resume);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        boolean result = resumeService.updateStatus(id, status);
        return result ? Result.success(result) : Result.error("更新状态失败");
    }

    @PutMapping("/tag/add")
    public Result<Boolean> addTag(@RequestParam Long resumeId, @RequestParam String tag) {
        boolean result = resumeService.addTag(resumeId, tag);
        return result ? Result.success(result) : Result.error("添加标签失败");
    }

    @PutMapping("/tag/remove")
    public Result<Boolean> removeTag(@RequestParam Long resumeId, @RequestParam String tag) {
        boolean result = resumeService.removeTag(resumeId, tag);
        return result ? Result.success(result) : Result.error("移除标签失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = resumeService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
