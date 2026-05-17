package com.example.personalweb.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.dto.*;
import com.example.personalweb.entity.Article;

/**
 * 文章服务接口
 * <p>
 * 提供文章相关的核心业务操作，包括前台已发布文章查询、文章详情浏览、
 * 后台文章管理（CRUD）等功能。
 */
public interface ArticleService {

    /**
     * 获取已发布的文章列表（前台展示）
     *
     * @param page       页码
     * @param size       每页条数
     * @param categoryId 分类ID（可选）
     * @param tag        标签筛选（可选）
     * @param keyword    关键词搜索（可选）
     * @return 分页文章列表
     */
    PageResult<ArticleVO> getPublishedList(int page, int size, Integer categoryId, String tag, String keyword);

    /**
     * 获取文章详情（前台展示）
     * <p>
     * 仅返回已发布状态的文章，并自动增加浏览次数。
     *
     * @param id 文章ID
     * @return 文章详情视图对象
     */
    ArticleVO getDetail(Integer id);

    /**
     * 分页获取文章管理列表（后台）
     *
     * @param page    页码
     * @param size    每页条数
     * @param status  文章状态（可选，null 表示全部）
     * @param keyword 标题关键词搜索（可选）
     * @return 分页文章列表
     */
    PageResult<ArticleVO> getAdminList(int page, int size, Integer status, String keyword);

    /**
     * 获取文章详情（后台管理）
     * <p>
     * 返回文章完整信息，不做状态限制。
     *
     * @param id 文章ID
     * @return 文章详情视图对象
     */
    ArticleVO getAdminDetail(Integer id);

    /**
     * 创建新文章
     *
     * @param req 文章创建请求
     * @return 新文章ID
     */
    Integer create(ArticleRequest req);

    /**
     * 更新文章信息
     *
     * @param id  文章ID
     * @param req 文章更新请求
     */
    void update(Integer id, ArticleRequest req);

    /**
     * 删除文章
     *
     * @param id 文章ID
     */
    void delete(Integer id);
}
