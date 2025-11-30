package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.EmployeeMapper;
import com.gd.hrmsbackend.model.entity.Employee;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {

    /**
     * P5: 获取所有员工列表
     */
    public List<Employee> getAllEmployees() {
        return list();
    }

    /**
     * P5: 根据ID查询单个员工档案
     */
    public Employee getEmployeeById(Integer id) {
        return getById(id);
    }

    // --- P5 招聘入职处理 (新增) ---
    /**
     * P5: 新增员工档案 (人事管理员录入/录用)
     * @param employee 员工实体
     * @return 成功返回 true
     */
    public boolean addEmployee(Employee employee) {
        // save() 是 Mybatis-Plus 提供的插入方法
        return save(employee);
    }

    // --- P5 员工信息维护 (修改) ---
    /**
     * P5: 修改员工档案信息
     * @param employee 员工实体
     * @return 成功返回 true
     */
    public boolean updateEmployee(Employee employee) {
        // updateById() 是 Mybatis-Plus 提供的根据主键更新方法
        return updateById(employee);
    }

    // --- P5 员工信息维护 (删除/离职) ---
    /**
     * P5: 删除员工档案 (逻辑删除或标记离职状态，这里使用物理删除方便测试)
     * @param id 员工ID
     * @return 成功返回 true
     */
    public boolean deleteEmployee(Integer id) {
        // removeById() 是 Mybatis-Plus 提供的根据主键删除方法
        return removeById(id);
    }
}