package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志数据访问层
 * 提供操作日志表的数据库操作，记录管理员的操作历史
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
