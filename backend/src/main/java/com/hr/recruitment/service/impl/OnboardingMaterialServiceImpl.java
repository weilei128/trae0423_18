package com.hr.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.OnboardingMaterial;
import com.hr.recruitment.mapper.OnboardingMaterialMapper;
import com.hr.recruitment.service.OnboardingMaterialService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class OnboardingMaterialServiceImpl extends ServiceImpl<OnboardingMaterialMapper, OnboardingMaterial> implements OnboardingMaterialService {

    private static final List<String> DEFAULT_MATERIALS = Arrays.asList(
            "身份证复印件",
            "学历学位证书复印件",
            "离职证明",
            "一寸照片",
            "体检报告",
            "银行卡复印件",
            "社保转移单"
    );

    @Override
    public List<OnboardingMaterial> getByOnboardingId(Long onboardingId) {
        return list(new LambdaQueryWrapper<OnboardingMaterial>()
                .eq(OnboardingMaterial::getOnboardingId, onboardingId)
                .orderByAsc(OnboardingMaterial::getSortOrder)
                .orderByAsc(OnboardingMaterial::getCreateTime));
    }

    @Override
    public boolean collectMaterial(Long id) {
        return update(new LambdaUpdateWrapper<OnboardingMaterial>()
                .eq(OnboardingMaterial::getId, id)
                .set(OnboardingMaterial::getCollected, 1)
                .set(OnboardingMaterial::getCollectedTime, LocalDateTime.now()));
    }

    @Override
    public boolean createDefaultMaterials(Long onboardingId) {
        for (int i = 0; i < DEFAULT_MATERIALS.size(); i++) {
            OnboardingMaterial material = new OnboardingMaterial();
            material.setOnboardingId(onboardingId);
            material.setMaterialName(DEFAULT_MATERIALS.get(i));
            material.setMaterialType("DOCUMENT");
            material.setIsRequired(1);
            material.setCollected(0);
            material.setSortOrder(i);
            save(material);
        }
        return true;
    }
}
