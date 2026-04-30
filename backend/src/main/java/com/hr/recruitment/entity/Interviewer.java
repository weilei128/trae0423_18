package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("interviewer")
public class Interviewer extends BaseEntity {

    private String name;
    private String gender;
    private String phone;
    private String email;
    private Long deptId;
    private String deptName;
    private String position;
    private String level;
    private String expertise;
    private String interviewTypes;
    private Integer interviewCount;
    private Integer available;
    private String workDays;
    private String availableTime;
    private String status;
    private String remark;
}
