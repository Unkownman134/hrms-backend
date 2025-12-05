package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.PerformanceEvaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

/**
 * R18-2: 绩效评估结果的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface PerformanceEvaluationMapper extends BaseMapper<PerformanceEvaluation> {

    /**
     * 根据 员工ID 和 月份 查找绩效评估结果。
     * 因为 Evaluation 表只有 GoalID，所以需要 JOIN t_performance_goal 表来确定是哪个员工、哪个月的。
     * * @param empId 员工ID
     * @param monthStr 月份字符串 (格式如 '2023-10')
     * @return 对应的评估结果，如果没有就返回 null
     */
    @Select("SELECT e.* FROM t_performance_evaluation e " +
            "INNER JOIN t_performance_goal g ON e.GoalID = g.GoalID " +
            "WHERE g.EmpID = #{empId} " +
            // 假设 Goal 表里有 StartDate 字段代表绩效月份，这里截取前7位 'YYYY-MM' 来匹配
            "AND DATE_FORMAT(g.StartDate, '%Y-%m') = #{monthStr} " +
            "LIMIT 1")
    PerformanceEvaluation selectByEmpIdAndMonth(@Param("empId") Integer empId, @Param("monthStr") String monthStr);
}