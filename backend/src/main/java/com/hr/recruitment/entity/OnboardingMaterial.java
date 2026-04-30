package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.recruitment.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("onboarding_material")
public class OnboardingMaterial extends BaseEntity {

    private Long onboardingId;
    private String materialName;
    private String materialType;
    private Integer isRequired;
    private Integer collected;
    private LocalDateTime collectedTime;
    private String filePath;
    private String remark;
    private Integer sortOrder;
}
