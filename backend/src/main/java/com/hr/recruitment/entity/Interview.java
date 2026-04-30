package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("interview")
public class Interview extends BaseEntity {

    private Long screeningId;
    private Long resumeId;
    private Long positionId;
    private String candidateName;
    private String phone;
    private String positionName;
    private String deptName;
    private Integer roundNumber;
    private String roundName;
    private String interviewType;
    private LocalDate interviewDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;
    private String interviewMethod;
    private String interviewers;
    private String interviewerIds;
    private String interviewSubjects;
    private BigDecimal score;
    private String result;
    private String evaluation;
    private String advantages;
    private String disadvantages;
    private String suggestions;
    private String nextRoundSuggestion;
    private Integer nextRoundNumber;
    private LocalDate nextRoundDate;
    private String status;
    private String remark;
}
