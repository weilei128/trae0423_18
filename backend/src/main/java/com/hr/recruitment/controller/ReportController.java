package com.hr.recruitment.controller;

import com.hr.recruitment.common.Result;
import com.hr.recruitment.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/channel-conversion")
    public Result<List<Map<String, Object>>> getChannelConversionRate() {
        List<Map<String, Object>> result = reportService.getChannelConversionRate();
        return Result.success(result);
    }

    @GetMapping("/position-fill-cycle")
    public Result<List<Map<String, Object>>> getPositionFillCycle() {
        List<Map<String, Object>> result = reportService.getPositionFillCycle();
        return Result.success(result);
    }

    @GetMapping("/interview-pass-rate")
    public Result<List<Map<String, Object>>> getInterviewPassRate() {
        List<Map<String, Object>> result = reportService.getInterviewPassRate();
        return Result.success(result);
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> getRecruitmentOverview() {
        Map<String, Object> result = reportService.getRecruitmentOverview();
        return Result.success(result);
    }

    @GetMapping("/monthly-hire-trend")
    public Result<List<Map<String, Object>>> getMonthlyHireTrend() {
        List<Map<String, Object>> result = reportService.getMonthlyHireTrend();
        return Result.success(result);
    }

    @GetMapping("/dept-stats")
    public Result<List<Map<String, Object>>> getDeptRecruitmentStats() {
        List<Map<String, Object>> result = reportService.getDeptRecruitmentStats();
        return Result.success(result);
    }
}
