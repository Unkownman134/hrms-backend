package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * R13: 考勤记录表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecord> {
}