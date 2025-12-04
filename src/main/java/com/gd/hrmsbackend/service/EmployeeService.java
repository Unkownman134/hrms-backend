package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.EmployeeMapper;
import com.gd.hrmsbackend.model.entity.Employee;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * R10: 员工信息表的业务逻辑层
 */
@Service
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {

    /**
     * 根据手机号查询员工，用于校验唯一性
     */
    public Employee getEmployeeByPhone(String phone) {
        if (phone == null) return null;
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("Phone", phone);
        return getOne(wrapper);
    }

    /**
     * 根据邮箱查询员工，用于校验唯一性
     */
    public Employee getEmployeeByEmail(String email) {
        if (email == null) return null;
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("Email", email);
        return getOne(wrapper);
    }

    /**
     * R15 辅助方法：根据职位ID查找所有员工。
     * 用于在提交申请时，系统随机分配当前审批人。
     * * @param positionId 审批人所需的职位ID
     * @return 满足该职位要求的所有员工列表
     */
    public List<Employee> findEmployeesByPositionId(Integer positionId) {
        if (positionId == null) {
            return Collections.emptyList();
        }

        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        // 假设 Employee 实体中 PositionID 字段对应的数据库列名是 "PositionID"
        wrapper.eq("PositionID", positionId);

        // 使用 MyBatis-Plus 的 list 方法执行查询
        return list(wrapper);
    }
}