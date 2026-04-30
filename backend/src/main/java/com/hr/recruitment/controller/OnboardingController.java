package com.hr.recruitment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.recruitment.common.PageResult;
import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Onboarding;
import com.hr.recruitment.service.OnboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/onboarding")
public class OnboardingController {

    @Autowired
    private OnboardingService onboardingService;

    @GetMapping("/page")
    public Result<PageResult<Onboarding>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Onboarding onboarding) {
        Page<Onboarding> page = new Page<>(current, size);
        Page<Onboarding> result = onboardingService.queryPage(page, onboarding);
        PageResult<Onboarding> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result<List<Onboarding>> list() {
        List<Onboarding> list = onboardingService.list();
        return Result.success(list);
    }

    @GetMapping("/offer/{offerId}")
    public Result<List<Onboarding>> getByOfferId(@PathVariable Long offerId) {
        List<Onboarding> list = onboardingService.getByOfferId(offerId);
        return Result.success(list);
    }

    @GetMapping("/resume/{resumeId}")
    public Result<List<Onboarding>> getByResumeId(@PathVariable Long resumeId) {
        List<Onboarding> list = onboardingService.getByResumeId(resumeId);
        return Result.success(list);
    }

    @GetMapping("/status/{status}")
    public Result<List<Onboarding>> getByStatus(@PathVariable String status) {
        List<Onboarding> list = onboardingService.getByStatus(status);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Onboarding> getById(@PathVariable Long id) {
        Onboarding onboarding = onboardingService.getById(id);
        return Result.success(onboarding);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = onboardingService.getOnboardingStats();
        return Result.success(stats);
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody Onboarding onboarding) {
        boolean result = onboardingService.createOnboarding(onboarding);
        return result ? Result.success(result) : Result.error("创建失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Onboarding onboarding) {
        boolean result = onboardingService.updateById(onboarding);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/collect-material/{id}")
    public Result<Boolean> collectMaterial(@PathVariable Long id, @RequestParam String material) {
        boolean result = onboardingService.collectMaterial(id, material);
        return result ? Result.success(result) : Result.error("收集材料失败");
    }

    @PutMapping("/background-check/{id}")
    public Result<Boolean> completeBackgroundCheck(@PathVariable Long id, @RequestParam String report) {
        boolean result = onboardingService.completeBackgroundCheck(id, report);
        return result ? Result.success(result) : Result.error("完成背调失败");
    }

    @PutMapping("/create-account/{id}")
    public Result<Boolean> createSystemAccount(@PathVariable Long id, @RequestParam String username, @RequestParam String password) {
        boolean result = onboardingService.createSystemAccount(id, username, password);
        return result ? Result.success(result) : Result.error("创建账号失败");
    }

    @PutMapping("/complete/{id}")
    public Result<Boolean> complete(@PathVariable Long id) {
        boolean result = onboardingService.completeOnboarding(id);
        return result ? Result.success(result) : Result.error("完成入职失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = onboardingService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
