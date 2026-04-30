package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Onboarding;

import java.util.List;
import java.util.Map;

public interface OnboardingService extends IService<Onboarding> {

    Page<Onboarding> queryPage(Page<Onboarding> page, Onboarding onboarding);

    boolean createOnboarding(Onboarding onboarding);

    boolean collectMaterial(Long id, String material);

    boolean completeBackgroundCheck(Long id, String report);

    boolean createSystemAccount(Long id, String username, String password);

    boolean completeOnboarding(Long id);

    List<Onboarding> getByOfferId(Long offerId);

    List<Onboarding> getByResumeId(Long resumeId);

    List<Onboarding> getByStatus(String status);

    Map<String, Object> getOnboardingStats();
}
