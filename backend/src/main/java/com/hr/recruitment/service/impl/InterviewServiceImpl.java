package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Interview;
import com.hr.recruitment.mapper.InterviewMapper;
import com.hr.recruitment.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InterviewServiceImpl extends ServiceImpl<InterviewMapper, Interview> implements InterviewService {

    @Autowired
    private InterviewerServiceImpl interviewerService;

    @Override
    public Page<Interview> queryPage(Page<Interview> page, Interview interview) {
        LambdaQueryWrapper<Interview> wrapper = new LambdaQueryWrapper<>();
        if (interview.getScreeningId() != null) {
            wrapper.eq(Interview::getScreeningId, interview.getScreeningId());
        }
        if (interview.getResumeId() != null) {
            wrapper.eq(Interview::getResumeId, interview.getResumeId());
        }
        if (interview.getPositionId() != null) {
            wrapper.eq(Interview::getPositionId, interview.getPositionId());
        }
        if (StrUtil.isNotBlank(interview.getCandidateName())) {
            wrapper.like(Interview::getCandidateName, interview.getCandidateName());
        }
        if (StrUtil.isNotBlank(interview.getStatus())) {
            wrapper.eq(Interview::getStatus, interview.getStatus());
        }
        if (interview.getRoundNumber() != null) {
            wrapper.eq(Interview::getRoundNumber, interview.getRoundNumber());
        }
        wrapper.orderByDesc(Interview::getInterviewDate)
                .orderByDesc(Interview::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean createInterview(Interview interview) {
        interview.setStatus("SCHEDULED");
        if (interview.getRoundNumber() == null) {
            interview.setRoundNumber(1);
        }
        if (StrUtil.isBlank(interview.getRoundName())) {
            interview.setRoundName("第" + interview.getRoundNumber() + "轮面试");
        }
        return save(interview);
    }

    @Override
    public boolean submitEvaluation(Interview interview) {
        Interview existing = getById(interview.getId());
        if (existing == null) {
            return false;
        }
        
        if (StrUtil.isNotBlank(interview.getInterviewers()) && 
            !StrUtil.equals(existing.getInterviewers(), interview.getInterviewers())) {
            String[] interviewers = interview.getInterviewers().split(",");
            for (String interviewer : interviewers) {
                List<com.hr.recruitment.entity.Interviewer> list = interviewerService.list(
                    new LambdaQueryWrapper<com.hr.recruitment.entity.Interviewer>()
                        .like(com.hr.recruitment.entity.Interviewer::getName, interviewer.trim())
                );
                if (!list.isEmpty()) {
                    interviewerService.incrementInterviewCount(list.get(0).getId());
                }
            }
        }
        
        return update(new LambdaUpdateWrapper<Interview>()
                .eq(Interview::getId, interview.getId())
                .set(Interview::getScore, interview.getScore())
                .set(Interview::getResult, interview.getResult())
                .set(Interview::getEvaluation, interview.getEvaluation())
                .set(Interview::getAdvantages, interview.getAdvantages())
                .set(Interview::getDisadvantages, interview.getDisadvantages())
                .set(Interview::getSuggestions, interview.getSuggestions())
                .set(Interview::getNextRoundSuggestion, interview.getNextRoundSuggestion())
                .set(Interview::getStatus, "EVALUATED"));
    }

    @Override
    public List<Interview> getByScreeningId(Long screeningId) {
        return list(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getScreeningId, screeningId)
                .orderByAsc(Interview::getRoundNumber));
    }

    @Override
    public List<Interview> getByResumeId(Long resumeId) {
        return list(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getResumeId, resumeId)
                .orderByDesc(Interview::getInterviewDate));
    }

    @Override
    public List<Interview> getByPositionId(Long positionId) {
        return list(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getPositionId, positionId)
                .orderByDesc(Interview::getInterviewDate));
    }

    @Override
    public List<Interview> getByInterviewer(String interviewer) {
        return list(new LambdaQueryWrapper<Interview>()
                .like(Interview::getInterviewers, interviewer)
                .orderByDesc(Interview::getInterviewDate));
    }

    @Override
    public List<Interview> getByStatus(String status) {
        return list(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getStatus, status)
                .orderByDesc(Interview::getInterviewDate));
    }

    @Override
    public Map<String, Object> getInterviewStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = count();
        long scheduledCount = count(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getStatus, "SCHEDULED"));
        long inProgressCount = count(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getStatus, "IN_PROGRESS"));
        long evaluatedCount = count(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getStatus, "EVALUATED"));
        long passedCount = count(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getResult, "PASSED"));
        long failedCount = count(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getResult, "FAILED"));
        
        stats.put("totalCount", totalCount);
        stats.put("scheduledCount", scheduledCount);
        stats.put("inProgressCount", inProgressCount);
        stats.put("evaluatedCount", evaluatedCount);
        stats.put("passedCount", passedCount);
        stats.put("failedCount", failedCount);
        
        return stats;
    }

    @Override
    public boolean passInterview(Long id) {
        return update(new LambdaUpdateWrapper<Interview>()
                .eq(Interview::getId, id)
                .set(Interview::getResult, "PASSED")
                .set(Interview::getStatus, "COMPLETED"));
    }

    @Override
    public boolean failInterview(Long id) {
        return update(new LambdaUpdateWrapper<Interview>()
                .eq(Interview::getId, id)
                .set(Interview::getResult, "FAILED")
                .set(Interview::getStatus, "COMPLETED"));
    }

    @Override
    public boolean scheduleNextRound(Long id, Interview nextInterview) {
        Interview current = getById(id);
        if (current == null) {
            return false;
        }
        
        nextInterview.setScreeningId(current.getScreeningId());
        nextInterview.setResumeId(current.getResumeId());
        nextInterview.setPositionId(current.getPositionId());
        nextInterview.setCandidateName(current.getCandidateName());
        nextInterview.setPhone(current.getPhone());
        nextInterview.setPositionName(current.getPositionName());
        nextInterview.setDeptName(current.getDeptName());
        nextInterview.setRoundNumber(current.getRoundNumber() + 1);
        nextInterview.setRoundName("第" + (current.getRoundNumber() + 1) + "轮面试");
        nextInterview.setStatus("SCHEDULED");
        
        return save(nextInterview);
    }
}
