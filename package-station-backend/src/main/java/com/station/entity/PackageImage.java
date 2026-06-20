package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

@Data
@TableName("package_image")
public class PackageImage {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long packageId;
    private String imageUrl;
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableLogic
    private Integer deleted;
}
