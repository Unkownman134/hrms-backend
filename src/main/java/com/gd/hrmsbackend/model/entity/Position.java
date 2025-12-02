package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * R9: 公司职位信息表 T_Position
 * 对应数据库结构：PosID, PosName, PosLevel, BaseSalaryLevel (FK)
 */
@Data
@TableName("t_position")
public class Position {

    // PosID: int, 主键, 自增 (职位ID)
    @TableId(value = "PosID", type = IdType.AUTO)
    private Integer posId;

    // PosName: varchar (职位名称)
    @TableField("PosName")
    private String posName;

    // PosLevel: varchar (职位等级)
    @TableField("PosLevel")
    private String posLevel;

    // BaseSalaryLevel: int, 外键 (关联薪酬标准ID)
    @TableField("BaseSalaryLevel")
    private Integer baseSalaryLevel;
}