package com.example.personalweb.service;

import com.example.personalweb.dto.CategoryRequest;
import com.example.personalweb.entity.Category;
import java.util.List;

/**
 * 文章分类服务接口
 * <p>
 * 提供文章分类的增删改查操作，支持按排序顺序列出所有分类，
 * 以及 slug 唯一性校验。
 */
public interface CategoryService {

    /**
     * 获取所有分类列表（按排序顺序）
     *
     * @return 分类实体列表
     */
    List<Category> listAll();

    /**
     * 创建新分类
     *
     * @param req 分类创建请求
     * @return 新分类ID
     */
    Integer create(CategoryRequest req);

    /**
     * 更新分类信息
     *
     * @param id  分类ID
     * @param req 分类更新请求
     */
    void update(Integer id, CategoryRequest req);

    /**
     * 删除分类
     * <p>
     * 若该分类下存在关联文章，则不允许删除。
     *
     * @param id 分类ID
     */
    void delete(Integer id);
}
