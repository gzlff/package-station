package com.station.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.station.entity.PackageImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PackageImageMapper extends BaseMapper<PackageImage> {

    List<String> selectUrlsByPackageId(@Param("packageId") Long packageId);

    void deleteByPackageId(@Param("packageId") Long packageId);
}
