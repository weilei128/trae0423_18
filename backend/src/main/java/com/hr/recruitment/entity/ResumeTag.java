package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resume_tag")
public class ResumeTag extends BaseEntity {

    private String tagName;
    private String tagColor;
    private String category;
    private String description;
    private Integer usageCount;
    private Integer sortOrder;
}
