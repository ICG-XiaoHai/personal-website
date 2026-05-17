package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分类数据访问层
 * 提供文章分类表的数据库操作
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
