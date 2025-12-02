package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * P1/DS5: 原始打卡数据表 T_Attendance_Record 的持久层接口
 * 负责员工APP打卡数据的存储和查询。
 */
@Mapper
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecord> {
    // MyBatis-Plus 提供了基础的CRUD方法
}