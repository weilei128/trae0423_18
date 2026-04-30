package com.hr.recruitment.service;

import java.util.List;
import java.util.Map;

public interface ReportService {

    List<Map<String, Object>> getChannelConversionRate();

    List<Map<String, Object>> getPositionFillCycle();

    List<Map<String, Object>> getInterviewPassRate();

    Map<String, Object> getRecruitmentOverview();

    List<Map<String, Object>> getMonthlyHireTrend();

    List<Map<String, Object>> getDeptRecruitmentStats();
}
