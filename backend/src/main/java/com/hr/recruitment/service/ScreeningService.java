package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Screening;

import java.util.List;
import java.util.Map;

public interface ScreeningService extends IService<Screening> {

    Page<Screening> queryPage(Page<Screening> page, Screening screening);

    boolean createScreening(Screening screening);

    boolean updateHrEvaluation(Long id, Screening screening);

    boolean updateTechnicalEvaluation(Long id, Screening screening);

    boolean updateManagerEvaluation(Long id, Screening screening);

    boolean scheduleInterview(Long id, Screening screening);

    List<Screening> getByResumeId(Long resumeId);

    List<Screening> getByPositionId(Long positionId);

    List<Screening> getByStatus(String status);

    Map<String, Object> getScreeningStats();

    boolean passScreening(Long id);

    boolean rejectScreening(Long id);
}
