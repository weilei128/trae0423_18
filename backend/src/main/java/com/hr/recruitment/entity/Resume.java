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
@TableName("resume")
public class Resume extends BaseEntity {

    private Long positionId;
    private String positionName;
    private String channel;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private String idCard;
    private LocalDate birthday;
    private Integer age;
    private String education;
    private String school;
    private String major;
    private LocalDate graduationDate;
    private String workExperience;
    private String currentCompany;
    private String currentPosition;
    private BigDecimal currentSalary;
    private String expectedSalary;
    private String jobIntention;
    private String resumeContent;
    private String resumeFilePath;
    private String tags;
    private String source;
    private String status;
    private Integer isDuplicate;
    private Long duplicateResumeId;
    private LocalDate firstInterviewDate;
    private LocalDate lastInterviewDate;
    private String remark;
}
