package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("screening")
public class Screening extends BaseEntity {

    private Long resumeId;
    private Long positionId;
    private String candidateName;
    private String phone;
    private String positionName;
    private String deptName;
    private String screeningLevel;
    private BigDecimal score;
    private String level;
    private String hrEvaluator;
    private String hrEvaluation;
    private LocalDate hrScreeningDate;
    private String technicalEvaluator;
    private String technicalEvaluation;
    private BigDecimal technicalScore;
    private LocalDate technicalScreeningDate;
    private String managerEvaluator;
    private String managerEvaluation;
    private BigDecimal managerScore;
    private LocalDate managerScreeningDate;
    private String overallEvaluation;
    private BigDecimal overallScore;
    private String result;
    private String interviewSuggestion;
    private LocalDate interviewDate;
    private String interviewLocation;
    private String interviewer;
    private String status;
    private String remark;
}
