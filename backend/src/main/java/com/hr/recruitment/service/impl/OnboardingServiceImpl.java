package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Onboarding;
import com.hr.recruitment.mapper.OnboardingMapper;
import com.hr.recruitment.service.OnboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OnboardingServiceImpl extends ServiceImpl<OnboardingMapper, Onboarding> implements OnboardingService {

    @Autowired
    private OnboardingMaterialServiceImpl onboardingMaterialService;

    @Override
    public Page<Onboarding> queryPage(Page<Onboarding> page, Onboarding onboarding) {
        LambdaQueryWrapper<Onboarding> wrapper = new LambdaQueryWrapper<>();
        if (onboarding.getOfferId() != null) {
            wrapper.eq(Onboarding::getOfferId, onboarding.getOfferId());
        }
        if (onboarding.getResumeId() != null) {
            wrapper.eq(Onboarding::getResumeId, onboarding.getResumeId());
        }
        if (StrUtil.isNotBlank(onboarding.getName())) {
            wrapper.like(Onboarding::getName, onboarding.getName());
        }
        if (StrUtil.isNotBlank(onboarding.getPhone())) {
            wrapper.eq(Onboarding::getPhone, onboarding.getPhone());
        }
        if (StrUtil.isNotBlank(onboarding.getStatus())) {
            wrapper.eq(Onboarding::getStatus, onboarding.getStatus());
        }
        if (StrUtil.isNotBlank(onboarding.getMaterialsStatus())) {
            wrapper.eq(Onboarding::getMaterialsStatus, onboarding.getMaterialsStatus());
        }
        if (StrUtil.isNotBlank(onboarding.getBackgroundCheckStatus())) {
            wrapper.eq(Onboarding::getBackgroundCheckStatus, onboarding.getBackgroundCheckStatus());
        }
        wrapper.orderByDesc(Onboarding::getEntryDate)
                .orderByDesc(Onboarding::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean createOnboarding(Onboarding onboarding) {
        onboarding.setStatus("INITIATED");
        onboarding.setMaterialsStatus("PENDING");
        onboarding.setBackgroundCheckStatus("PENDING");
        onboarding.setSystemAccountStatus("PENDING");
        onboarding.setDeviceStatus("PENDING");
        
        boolean saved = save(onboarding);
        if (saved) {
            onboardingMaterialService.createDefaultMaterials(onboarding.getId());
        }
        return saved;
    }

    @Override
    public boolean collectMaterial(Long id, String material) {
        Onboarding onboarding = getById(id);
        if (onboarding == null) {
            return false;
        }
        
        Set<String> collected = new LinkedHashSet<>();
        if (StrUtil.isNotBlank(onboarding.getCollectedMaterials())) {
            collected.addAll(Arrays.asList(onboarding.getCollectedMaterials().split(",")));
        }
        collected.add(material);
        
        return update(new LambdaUpdateWrapper<Onboarding>()
                .eq(Onboarding::getId, id)
                .set(Onboarding::getCollectedMaterials, String.join(",", collected))
                .set(Onboarding::getMaterialsStatus, "IN_PROGRESS"));
    }

    @Override
    public boolean completeBackgroundCheck(Long id, String report) {
        return update(new LambdaUpdateWrapper<Onboarding>()
                .eq(Onboarding::getId, id)
                .set(Onboarding::getBackgroundCheckStatus, "COMPLETED")
                .set(Onboarding::getBackgroundCheckReport, report)
                .set(Onboarding::getBackgroundCheckDate, LocalDate.now()));
    }

    @Override
    public boolean createSystemAccount(Long id, String username, String password) {
        return update(new LambdaUpdateWrapper<Onboarding>()
                .eq(Onboarding::getId, id)
                .set(Onboarding::getSystemAccountStatus, "COMPLETED")
                .set(Onboarding::getAccountUsername, username)
                .set(Onboarding::getAccountPassword, password)
                .set(Onboarding::getAccountCreateDate, LocalDate.now()));
    }

    @Override
    public boolean completeOnboarding(Long id) {
        return update(new LambdaUpdateWrapper<Onboarding>()
                .eq(Onboarding::getId, id)
                .set(Onboarding::getStatus, "COMPLETED")
                .set(Onboarding::getCompletedDate, LocalDate.now()));
    }

    @Override
    public List<Onboarding> getByOfferId(Long offerId) {
        return list(new LambdaQueryWrapper<Onboarding>()
                .eq(Onboarding::getOfferId, offerId)
                .orderByDesc(Onboarding::getCreateTime));
    }

    @Override
    public List<Onboarding> getByResumeId(Long resumeId) {
        return list(new LambdaQueryWrapper<Onboarding>()
                .eq(Onboarding::getResumeId, resumeId)
                .orderByDesc(Onboarding::getEntryDate));
    }

    @Override
    public List<Onboarding> getByStatus(String status) {
        return list(new LambdaQueryWrapper<Onboarding>()
                .eq(Onboarding::getStatus, status)
                .orderByDesc(Onboarding::getEntryDate));
    }

    @Override
    public Map<String, Object> getOnboardingStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = count();
        long initiatedCount = count(new LambdaQueryWrapper<Onboarding>()
                .eq(Onboarding::getStatus, "INITIATED"));
        long inProgressCount = count(new LambdaQueryWrapper<Onboarding>()
                .eq(Onboarding::getStatus, "IN_PROGRESS"));
        long completedCount = count(new LambdaQueryWrapper<Onboarding>()
                .eq(Onboarding::getStatus, "COMPLETED"));
        
        stats.put("totalCount", totalCount);
        stats.put("initiatedCount", initiatedCount);
        stats.put("inProgressCount", inProgressCount);
        stats.put("completedCount", completedCount);
        
        return stats;
    }
}
