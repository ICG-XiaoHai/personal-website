package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.Article;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章数据访问层
 * 提供文章表的增删改查操作，继承MyBatis-Plus基础Mapper
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
