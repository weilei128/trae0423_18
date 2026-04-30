package com.hr.recruitment.controller;

import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.OnboardingMaterial;
import com.hr.recruitment.service.OnboardingMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/onboarding-material")
public class OnboardingMaterialController {

    @Autowired
    private OnboardingMaterialService onboardingMaterialService;

    @GetMapping("/list")
    public Result<List<OnboardingMaterial>> list() {
        List<OnboardingMaterial> list = onboardingMaterialService.list();
        return Result.success(list);
    }

    @GetMapping("/onboarding/{onboardingId}")
    public Result<List<OnboardingMaterial>> getByOnboardingId(@PathVariable Long onboardingId) {
        List<OnboardingMaterial> list = onboardingMaterialService.getByOnboardingId(onboardingId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<OnboardingMaterial> getById(@PathVariable Long id) {
        OnboardingMaterial material = onboardingMaterialService.getById(id);
        return Result.success(material);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody OnboardingMaterial material) {
        if (material.getIsRequired() == null) {
            material.setIsRequired(1);
        }
        if (material.getCollected() == null) {
            material.setCollected(0);
        }
        boolean result = onboardingMaterialService.save(material);
        return result ? Result.success(result) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody OnboardingMaterial material) {
        boolean result = onboardingMaterialService.updateById(material);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/collect/{id}")
    public Result<Boolean> collect(@PathVariable Long id) {
        boolean result = onboardingMaterialService.collectMaterial(id);
        return result ? Result.success(result) : Result.error("收集失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = onboardingMaterialService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
