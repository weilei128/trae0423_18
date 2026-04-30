package com.hr.recruitment.controller;

import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.ResumeTag;
import com.hr.recruitment.service.ResumeTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resume-tag")
public class ResumeTagController {

    @Autowired
    private ResumeTagService resumeTagService;

    @GetMapping("/list")
    public Result<List<ResumeTag>> list() {
        List<ResumeTag> list = resumeTagService.getAll();
        return Result.success(list);
    }

    @GetMapping("/category/{category}")
    public Result<List<ResumeTag>> getByCategory(@PathVariable String category) {
        List<ResumeTag> list = resumeTagService.getByCategory(category);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<ResumeTag> getById(@PathVariable Long id) {
        ResumeTag tag = resumeTagService.getById(id);
        return Result.success(tag);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody ResumeTag tag) {
        if (!resumeTagService.checkTagNameUnique(tag)) {
            return Result.error("标签名称已存在");
        }
        if (tag.getUsageCount() == null) {
            tag.setUsageCount(0);
        }
        boolean result = resumeTagService.save(tag);
        return result ? Result.success(result) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody ResumeTag tag) {
        if (!resumeTagService.checkTagNameUnique(tag)) {
            return Result.error("标签名称已存在");
        }
        boolean result = resumeTagService.updateById(tag);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = resumeTagService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
