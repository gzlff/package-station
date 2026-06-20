package com.station.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.dto.PackageQueryRequest;
import com.station.entity.PackageInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PackageInfoMapper extends BaseMapper<PackageInfo> {

    IPage<PackageInfo> selectPackagePage(Page<PackageInfo> page, @Param("query") PackageQueryRequest query);

    List<PackageInfo> selectPendingByPhone(@Param("phone") String phone);

    List<PackageInfo> selectDetailById(@Param("id") Long id);

    Map<String, Object> selectDashboardStats();
}
