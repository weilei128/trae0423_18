package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Screening;
import com.hr.recruitment.mapper.ScreeningMapper;
import com.hr.recruitment.service.ScreeningService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScreeningServiceImpl extends ServiceImpl<ScreeningMapper, Screening> implements ScreeningService {

    @Override
    public Page<Screening> queryPage(Page<Screening> page, Screening screening) {
        LambdaQueryWrapper<Screening> wrapper = new LambdaQueryWrapper<>();
        if (screening.getResumeId() != null) {
            wrapper.eq(Screening::getResumeId, screening.getResumeId());
        }
        if (screening.getPositionId() != null) {
            wrapper.eq(Screening::getPositionId, screening.getPositionId());
        }
        if (StrUtil.isNotBlank(screening.getCandidateName())) {
            wrapper.like(Screening::getCandidateName, screening.getCandidateName());
        }
        if (StrUtil.isNotBlank(screening.getPhone())) {
            wrapper.eq(Screening::getPhone, screening.getPhone());
        }
        if (StrUtil.isNotBlank(screening.getStatus())) {
            wrapper.eq(Screening::getStatus, screening.getStatus());
        }
        if (StrUtil.isNotBlank(screening.getLevel())) {
            wrapper.eq(Screening::getLevel, screening.getLevel());
        }
        wrapper.orderByDesc(Screening::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean createScreening(Screening screening) {
        screening.setStatus("INITIAL");
        return save(screening);
    }

    @Override
    public boolean updateHrEvaluation(Long id, Screening screening) {
        return update(new LambdaUpdateWrapper<Screening>()
                .eq(Screening::getId, id)
                .set(Screening::getHrEvaluator, screening.getHrEvaluator())
                .set(Screening::getHrEvaluation, screening.getHrEvaluation())
                .set(Screening::getHrScreeningDate, LocalDate.now())
                .set(Screening::getStatus, "HR_SCREENED"));
    }

    @Override
    public boolean updateTechnicalEvaluation(Long id, Screening screening) {
        return update(new LambdaUpdateWrapper<Screening>()
                .eq(Screening::getId, id)
                .set(Screening::getTechnicalEvaluator, screening.getTechnicalEvaluator())
                .set(Screening::getTechnicalEvaluation, screening.getTechnicalEvaluation())
                .set(Screening::getTechnicalScore, screening.getTechnicalScore())
                .set(Screening::getTechnicalScreeningDate, LocalDate.now())
                .set(Screening::getStatus, "TECHNICAL_SCREENED"));
    }

    @Override
    public boolean updateManagerEvaluation(Long id, Screening screening) {
        Screening existing = getById(id);
        if (existing == null) {
            return false;
        }
        
        BigDecimal techScore = existing.getTechnicalScore() != null ? existing.getTechnicalScore() : BigDecimal.ZERO;
        BigDecimal managerScore = screening.getManagerScore() != null ? screening.getManagerScore() : BigDecimal.ZERO;
        BigDecimal overallScore = techScore.add(managerScore).divide(BigDecimal.valueOf(2), 2, BigDecimal.ROUND_HALF_UP);
        
        String level;
        if (overallScore.compareTo(BigDecimal.valueOf(4.0)) >= 0) {
            level = "S";
        } else if (overallScore.compareTo(BigDecimal.valueOf(3.0)) >= 0) {
            level = "A";
        } else if (overallScore.compareTo(BigDecimal.valueOf(2.0)) >= 0) {
            level = "B";
        } else {
            level = "C";
        }
        
        return update(new LambdaUpdateWrapper<Screening>()
                .eq(Screening::getId, id)
                .set(Screening::getManagerEvaluator, screening.getManagerEvaluator())
                .set(Screening::getManagerEvaluation, screening.getManagerEvaluation())
                .set(Screening::getManagerScore, screening.getManagerScore())
                .set(Screening::getManagerScreeningDate, LocalDate.now())
                .set(Screening::getOverallEvaluation, screening.getOverallEvaluation())
                .set(Screening::getOverallScore, overallScore)
                .set(Screening::getLevel, level)
                .set(Screening::getStatus, "MANAGER_SCREENED"));
    }

    @Override
    public boolean scheduleInterview(Long id, Screening screening) {
        return update(new LambdaUpdateWrapper<Screening>()
                .eq(Screening::getId, id)
                .set(Screening::getInterviewDate, screening.getInterviewDate())
                .set(Screening::getInterviewLocation, screening.getInterviewLocation())
                .set(Screening::getInterviewer, screening.getInterviewer())
                .set(Screening::getInterviewSuggestion, screening.getInterviewSuggestion())
                .set(Screening::getStatus, "INTERVIEW_SCHEDULED"));
    }

    @Override
    public List<Screening> getByResumeId(Long resumeId) {
        return list(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getResumeId, resumeId)
                .orderByDesc(Screening::getCreateTime));
    }

    @Override
    public List<Screening> getByPositionId(Long positionId) {
        return list(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getPositionId, positionId)
                .orderByDesc(Screening::getCreateTime));
    }

    @Override
    public List<Screening> getByStatus(String status) {
        return list(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, status)
                .orderByDesc(Screening::getCreateTime));
    }

    @Override
    public Map<String, Object> getScreeningStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = count();
        long initialCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "INITIAL"));
        long hrScreenedCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "HR_SCREENED"));
        long technicalScreenedCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "TECHNICAL_SCREENED"));
        long managerScreenedCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "MANAGER_SCREENED"));
        long interviewScheduledCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "INTERVIEW_SCHEDULED"));
        long passedCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "PASSED"));
        long rejectedCount = count(new LambdaQueryWrapper<Screening>()
                .eq(Screening::getStatus, "REJECTED"));
        
        stats.put("totalCount", totalCount);
        stats.put("initialCount", initialCount);
        stats.put("hrScreenedCount", hrScreenedCount);
        stats.put("technicalScreenedCount", technicalScreenedCount);
        stats.put("managerScreenedCount", managerScreenedCount);
        stats.put("interviewScheduledCount", interviewScheduledCount);
        stats.put("passedCount", passedCount);
        stats.put("rejectedCount", rejectedCount);
        
        return stats;
    }

    @Override
    public boolean passScreening(Long id) {
        return update(new LambdaUpdateWrapper<Screening>()
                .eq(Screening::getId, id)
                .set(Screening::getStatus, "PASSED")
                .set(Screening::getResult, "PASSED"));
    }

    @Override
    public boolean rejectScreening(Long id) {
        return update(new LambdaUpdateWrapper<Screening>()
                .eq(Screening::getId, id)
                .set(Screening::getStatus, "REJECTED")
                .set(Screening::getResult, "REJECTED"));
    }
}
