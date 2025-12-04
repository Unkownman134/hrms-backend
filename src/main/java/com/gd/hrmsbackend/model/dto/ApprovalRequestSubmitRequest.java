package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

/**
 * R15: 员工提交申请单的请求体
 */
@Data
public class ApprovalRequestSubmitRequest {

    @NotNull(message = "发起人EmpID不能为空")
    private Integer empId;

    @NotNull(message = "申请类型RequestType不能为空")
    private String requestType;

    @NotNull(message = "开始日期StartDate不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期EndDate不能为空")
    private LocalDate endDate;

    private String reason; // 允许为空
}