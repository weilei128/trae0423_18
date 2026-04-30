package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("onboarding")
public class Onboarding extends BaseEntity {

    private Long offerId;
    private Long resumeId;
    private Long positionId;
    private String employeeNo;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private String idCard;
    private LocalDate birthday;
    private String address;
    private String emergencyContact;
    private String emergencyPhone;
    private String positionName;
    private Long deptId;
    private String deptName;
    private String jobType;
    private LocalDate entryDate;
    private String workLocation;
    private String reportAddress;
    private String materialsStatus;
    private String collectedMaterials;
    private String missingMaterials;
    private String backgroundCheckStatus;
    private String backgroundCheckReport;
    private LocalDate backgroundCheckDate;
    private String systemAccountStatus;
    private String accountUsername;
    private String accountPassword;
    private LocalDate accountCreateDate;
    private String deviceStatus;
    private String assignedDevices;
    private String status;
    private LocalDate completedDate;
    private String handler;
    private String remark;
}
