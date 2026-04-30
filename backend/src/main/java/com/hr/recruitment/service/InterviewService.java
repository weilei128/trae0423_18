package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Interview;

import java.util.List;
import java.util.Map;

public interface InterviewService extends IService<Interview> {

    Page<Interview> queryPage(Page<Interview> page, Interview interview);

    boolean createInterview(Interview interview);

    boolean submitEvaluation(Interview interview);

    List<Interview> getByScreeningId(Long screeningId);

    List<Interview> getByResumeId(Long resumeId);

    List<Interview> getByPositionId(Long positionId);

    List<Interview> getByInterviewer(String interviewer);

    List<Interview> getByStatus(String status);

    Map<String, Object> getInterviewStats();

    boolean passInterview(Long id);

    boolean failInterview(Long id);

    boolean scheduleNextRound(Long id, Interview nextInterview);
}
