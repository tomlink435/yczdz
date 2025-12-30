package com.yancheng.buddyfinder.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * 创建找搭子需求的数据传输对象
 * 用于接收前端提交的表单数据
 */
@Data
public class CreateBuddyRequestDTO {

    /**
     * 发布者ID（实际项目中应该从登录用户获取）
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 活动标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    /**
     * 活动描述
     */
    @Size(max = 2000, message = "描述长度不能超过2000个字符")
    private String description;

    /**
     * 活动分类
     */
    @NotBlank(message = "分类不能为空")
    private String category;

    /**
     * 活动地点
     */
    @Size(max = 200, message = "地点长度不能超过200个字符")
    private String location;

    /**
     * 活动时间
     */
    @NotNull(message = "活动时间不能为空")
    @Future(message = "活动时间必须是未来时间")
    private LocalDateTime activityTime;

    /**
     * 需要人数
     */
    @NotNull(message = "需要人数不能为空")
    @Min(value = 1, message = "需要人数至少为1")
    @Max(value = 100, message = "需要人数不能超过100")
    private Integer requiredCount;

    /**
     * 性别要求：ALL-不限，M-仅男，F-仅女
     */
    private String genderRequirement = "ALL";

    /**
     * 最小年龄
     */
    @Min(value = 0, message = "最小年龄不能小于0")
    @Max(value = 150, message = "最小年龄不能超过150")
    private Integer minAge;

    /**
     * 最大年龄
     */
    @Min(value = 0, message = "最大年龄不能小于0")
    @Max(value = 150, message = "最大年龄不能超过150")
    private Integer maxAge;

    /**
     * 联系方式
     */
    @Size(max = 100, message = "联系方式长度不能超过100个字符")
    private String contact;
}

