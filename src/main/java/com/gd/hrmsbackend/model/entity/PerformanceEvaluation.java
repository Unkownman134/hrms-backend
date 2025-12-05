package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * R18-2: 绩效评估结果 T_Performance_Evaluation
 * 对应数据库结构：EvaluationID, GoalID, ManagerID, FinalRating, EvaluationText, EvaluationDate
 */
@Data
@TableName("t_performance_evaluation")
public class PerformanceEvaluation {

    @TableId(value = "EvaluationID", type = IdType.AUTO)
    private Integer evaluationId;

    @TableField("GoalID")
    private Integer goalId; // 绩效目标外键

    @TableField("ManagerID")
    private Integer managerId; // 评估人外键

    @TableField("FinalRating")
    private String finalRating; // 最终等级 (A, B, C, D)

    @TableField("EvaluationText")
    private String evaluationText; // 评估文本/评论

    @TableField("EvaluationDate")
    private LocalDateTime evaluationDate; // 评估完成时间
}