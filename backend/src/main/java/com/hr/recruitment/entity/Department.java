package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("department")
public class Department extends BaseEntity {

    private String deptName;
    private String deptCode;
    private Long parentId;
    private String manager;
    private String managerPhone;
    private String description;
    private Integer status;
    private Integer sortOrder;
}
