package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.OnboardingMaterial;

import java.util.List;

public interface OnboardingMaterialService extends IService<OnboardingMaterial> {

    List<OnboardingMaterial> getByOnboardingId(Long onboardingId);

    boolean collectMaterial(Long id);

    boolean createDefaultMaterials(Long onboardingId);
}
