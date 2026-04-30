package com.hr.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.recruitment.entity.Interview;
import com.hr.recruitment.entity.Offer;
import com.hr.recruitment.entity.Position;
import com.hr.recruitment.entity.Resume;
import com.hr.recruitment.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private OfferService offerService;

    @Autowired
    private DepartmentService departmentService;

    @Override
    public List<Map<String, Object>> getChannelConversionRate() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Resume> allResumes = resumeService.list();
        Map<String, List<Resume>> channelMap = new HashMap<>();
        
        for (Resume resume : allResumes) {
            String channel = resume.getChannel() != null ? resume.getChannel() : "未知渠道";
            channelMap.computeIfAbsent(channel, k -> new ArrayList<>()).add(resume);
        }
        
        for (Map.Entry<String, List<Resume>> entry : channelMap.entrySet()) {
            String channel = entry.getKey();
            List<Resume> channelResumes = entry.getValue();
            
            long totalCount = channelResumes.size();
            long hiredCount = channelResumes.stream()
                    .filter(r -> "HIRED".equals(r.getStatus()))
                    .count();
            
            BigDecimal conversionRate = totalCount > 0 
                    ? BigDecimal.valueOf(hiredCount).divide(BigDecimal.valueOf(totalCount), 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            
            Map<String, Object> item = new HashMap<>();
            item.put("channel", channel);
            item.put("totalCount", totalCount);
            item.put("hiredCount", hiredCount);
            item.put("conversionRate", conversionRate);
            result.add(item);
        }
        
        result.sort((a, b) -> ((BigDecimal) b.get("conversionRate")).compareTo((BigDecimal) a.get("conversionRate")));
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getPositionFillCycle() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Position> positions = positionService.list(new LambdaQueryWrapper<Position>()
                .ne(Position::getStatus, "DRAFT"));
        
        for (Position position : positions) {
            if (position.getCreateTime() == null) continue;
            
            Map<String, Object> item = new HashMap<>();
            item.put("positionId", position.getId());
            item.put("positionName", position.getPositionName());
            item.put("deptName", position.getDeptName());
            item.put("headcount", position.getHeadcount());
            item.put("filledCount", position.getFilledCount());
            
            List<Resume> hires = resumeService.list(new LambdaQueryWrapper<Resume>()
                    .eq(Resume::getPositionId, position.getId())
                    .eq(Resume::getStatus, "HIRED"));
            
            if (!hires.isEmpty() && hires.get(0).getCreateTime() != null) {
                long days = ChronoUnit.DAYS.between(
                        position.getCreateTime().toLocalDate(),
                        hires.get(0).getCreateTime().toLocalDate()
                );
                item.put("fillDays", days);
            } else {
                item.put("fillDays", -1);
            }
            
            item.put("hireCount", hires.size());
            result.add(item);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getInterviewPassRate() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Interview> interviews = interviewService.list(new LambdaQueryWrapper<Interview>()
                .isNotNull(Interview::getResult));
        
        Map<Integer, Map<String, Long>> roundStats = new HashMap<>();
        
        for (Interview interview : interviews) {
            Integer round = interview.getRoundNumber() != null ? interview.getRoundNumber() : 1;
            roundStats.computeIfAbsent(round, k -> new HashMap<>());
            
            Map<String, Long> stats = roundStats.get(round);
            stats.merge("total", 1L, Long::sum);
            
            if ("PASSED".equals(interview.getResult())) {
                stats.merge("passed", 1L, Long::sum);
            } else if ("FAILED".equals(interview.getResult())) {
                stats.merge("failed", 1L, Long::sum);
            }
        }
        
        for (Map.Entry<Integer, Map<String, Long>> entry : roundStats.entrySet()) {
            Integer round = entry.getKey();
            Map<String, Long> stats = entry.getValue();
            
            long total = stats.getOrDefault("total", 0L);
            long passed = stats.getOrDefault("passed", 0L);
            long failed = stats.getOrDefault("failed", 0L);
            
            BigDecimal passRate = total > 0 
                    ? BigDecimal.valueOf(passed).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            
            Map<String, Object> item = new HashMap<>();
            item.put("roundNumber", round);
            item.put("roundName", "第" + round + "轮面试");
            item.put("totalCount", total);
            item.put("passedCount", passed);
            item.put("failedCount", failed);
            item.put("passRate", passRate);
            result.add(item);
        }
        
        result.sort(Comparator.comparingInt(a -> (Integer) a.get("roundNumber")));
        
        return result;
    }

    @Override
    public Map<String, Object> getRecruitmentOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        Map<String, Object> positionStats = positionService.getPositionStats();
        Map<String, Object> resumeStats = resumeService.getResumeStats();
        Map<String, Object> interviewStats = interviewService.getInterviewStats();
        Map<String, Object> offerStats = offerService.getOfferStats();
        
        overview.put("position", positionStats);
        overview.put("resume", resumeStats);
        overview.put("interview", interviewStats);
        overview.put("offer", offerStats);
        
        long totalResumes = (Long) resumeStats.getOrDefault("totalCount", 0L);
        long hiredResumes = (Long) resumeStats.getOrDefault("hiredCount", 0L);
        BigDecimal overallConversionRate = totalResumes > 0 
                ? BigDecimal.valueOf(hiredResumes).divide(BigDecimal.valueOf(totalResumes), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        overview.put("overallConversionRate", overallConversionRate);
        
        return overview;
    }

    @Override
    public List<Map<String, Object>> getMonthlyHireTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Resume> hiredResumes = resumeService.list(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "HIRED")
                .isNotNull(Resume::getCreateTime)
                .orderByAsc(Resume::getCreateTime));
        
        Map<String, Long> monthMap = new LinkedHashMap<>();
        
        for (Resume resume : hiredResumes) {
            if (resume.getCreateTime() == null) continue;
            LocalDateTime time = resume.getCreateTime();
            String month = String.format("%d-%02d", time.getYear(), time.getMonthValue());
            monthMap.merge(month, 1L, Long::sum);
        }
        
        for (Map.Entry<String, Long> entry : monthMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", entry.getKey());
            item.put("hireCount", entry.getValue());
            result.add(item);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getDeptRecruitmentStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Position> positions = positionService.list();
        Map<Long, String> deptNameMap = new HashMap<>();
        Map<Long, Long> deptPositionCount = new HashMap<>();
        Map<Long, Long> deptResumeCount = new HashMap<>();
        Map<Long, Long> deptHireCount = new HashMap<>();
        
        for (Position position : positions) {
            Long deptId = position.getDeptId();
            if (deptId == null) continue;
            
            deptNameMap.put(deptId, position.getDeptName());
            deptPositionCount.merge(deptId, 1L, Long::sum);
            
            List<Resume> resumes = resumeService.list(new LambdaQueryWrapper<Resume>()
                    .eq(Resume::getPositionId, position.getId()));
            deptResumeCount.merge(deptId, (long) resumes.size(), Long::sum);
            
            long hireCount = resumes.stream()
                    .filter(r -> "HIRED".equals(r.getStatus()))
                    .count();
            deptHireCount.merge(deptId, hireCount, Long::sum);
        }
        
        for (Map.Entry<Long, String> entry : deptNameMap.entrySet()) {
            Long deptId = entry.getKey();
            String deptName = entry.getValue();
            
            Map<String, Object> item = new HashMap<>();
            item.put("deptId", deptId);
            item.put("deptName", deptName);
            item.put("positionCount", deptPositionCount.getOrDefault(deptId, 0L));
            item.put("resumeCount", deptResumeCount.getOrDefault(deptId, 0L));
            item.put("hireCount", deptHireCount.getOrDefault(deptId, 0L));
            
            long resumeCount = deptResumeCount.getOrDefault(deptId, 0L);
            long hireCount = deptHireCount.getOrDefault(deptId, 0L);
            BigDecimal conversionRate = resumeCount > 0 
                    ? BigDecimal.valueOf(hireCount).divide(BigDecimal.valueOf(resumeCount), 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            item.put("conversionRate", conversionRate);
            
            result.add(item);
        }
        
        return result;
    }
}
