package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员用户数据访问层
 * 提供管理员用户表的数据库操作，用于登录认证和用户管理
 */
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUser> {
}
