package com.yancheng.buddyfinder.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

/**
 * 创建申请的数据传输对象
 */
@Data
public class CreateApplicationDTO {

    /**
     * 找搭子需求ID
     */
    @NotNull(message = "找搭子需求ID不能为空")
    private Long buddyRequestId;

    /**
     * 申请人ID（实际项目中应该从登录用户获取）
     */
    @NotNull(message = "申请人ID不能为空")
    private Long applicantId;

    /**
     * 申请留言
     */
    @Size(max = 500, message = "申请留言长度不能超过500个字符")
    private String message;
}

