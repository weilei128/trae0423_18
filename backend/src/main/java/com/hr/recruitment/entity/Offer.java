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
@TableName("offer")
public class Offer extends BaseEntity {

    private Long interviewId;
    private Long resumeId;
    private Long positionId;
    private String candidateName;
    private String phone;
    private String email;
    private String idCard;
    private String positionName;
    private Long deptId;
    private String deptName;
    private String jobType;
    private String jobLocation;
    private BigDecimal baseSalary;
    private BigDecimal performanceSalary;
    private BigDecimal annualBonus;
    private String benefits;
    private String probationPeriod;
    private BigDecimal probationSalary;
    private LocalDate entryDate;
    private String workLocation;
    private String reportAddress;
    private LocalDate offerDate;
    private LocalDate validUntil;
    private String offerContent;
    private String offerFilePath;
    private String sendMethod;
    private LocalDate sendDate;
    private String candidateResponse;
    private LocalDate responseDate;
    private String rejectReason;
    private String status;
    private String archivedBy;
    private LocalDate archiveDate;
    private String remark;
}
