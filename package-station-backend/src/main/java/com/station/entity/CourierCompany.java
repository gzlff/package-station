package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

@Data
@TableName("courier_company")
public class CourierCompany {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String code;
    private String contactPhone;
    private Integer sortOrder;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableLogic
    private Integer deleted;
}
