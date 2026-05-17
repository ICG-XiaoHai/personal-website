package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.ContactMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 留言数据访问层
 * 提供留言表的数据库操作，支持留言审核流程
 */
@Mapper
public interface ContactMessageMapper extends BaseMapper<ContactMessage> {
}
