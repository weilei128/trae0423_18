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
@TableName("position")
public class Position extends BaseEntity {

    private String positionName;
    private String positionCode;
    private Long deptId;
    private String deptName;
    private String jobLocation;
    private String jobType;
    private String experience;
    private String education;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private Integer headcount;
    private Integer filledCount;
    private String jobDescription;
    private String jobRequirements;
    private String benefits;
    private String channel;
    private String recruiter;
    private String recruiterPhone;
    private LocalDate deadline;
    private String status;
    private Integer isUrgent;
    private Integer priority;
}
