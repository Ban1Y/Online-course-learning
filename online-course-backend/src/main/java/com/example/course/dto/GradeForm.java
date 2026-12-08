package com.example.course.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** 作业批改表单（负责人：后端B） */
@Data
public class GradeForm {

    @NotNull(message = "请填写分数")
    @DecimalMin(value = "0", message = "分数不能小于 0")
    @DecimalMax(value = "100", message = "分数不能大于 100")
    private BigDecimal score;

    private String comment;
}
