package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@TableName("package_info")
public class PackageInfo {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String trackingNo;
    private String recipientPhone;
    private String recipientName;
    private Long courierCompanyId;
    private String courierCompanyName;
    private String shelfLocation;
    /** 0待取件 1已取件 */
    private Integer status;
    private Date inboundTime;
    private Date outboundTime;
    private Long operatorId;
    private String operatorName;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private List<String> imageUrls;

    @TableField(exist = false)
    private Boolean overdue;

    @TableField(exist = false)
    private Long overdueHours;
}
