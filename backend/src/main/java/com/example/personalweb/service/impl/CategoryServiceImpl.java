package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.personalweb.dto.CategoryRequest;
import com.example.personalweb.entity.Article;
import com.example.personalweb.entity.Category;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.ArticleMapper;
import com.example.personalweb.mapper.CategoryMapper;
import com.example.personalweb.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 文章分类服务实现类
 * <p>
 * 实现文章分类的增删改查操作，包含 slug 唯一性校验，
 * 以及删除前检查分类下是否存在关联文章的业务规则。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final ArticleMapper articleMapper;

    @Override
    public List<Category> listAll() {
        log.info("获取所有分类列表");
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
        log.info("获取所有分类列表成功: 返回{}条记录", categories.size());
        return categories;
    }

    @Override
    @Transactional
    public Integer create(CategoryRequest req) {
        log.info("创建分类: name={}, slug={}", req.getName(), req.getSlug());
        // check slug unique
        if (categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getSlug, req.getSlug())) > 0) {
            log.warn("创建分类失败 - slug 已存在: slug={}", req.getSlug());
            throw new BusinessException(400, "slug 已存在");
        }
        Category cat = new Category();
        cat.setName(req.getName());
        cat.setSlug(req.getSlug());
        cat.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        categoryMapper.insert(cat);
        log.info("创建分类成功: id={}, name={}", cat.getId(), req.getName());
        return cat.getId();
    }

    @Override
    @Transactional
    public void update(Integer id, CategoryRequest req) {
        log.info("更新分类: id={}, name={}, slug={}", id, req.getName(), req.getSlug());
        Category cat = categoryMapper.selectById(id);
        if (cat == null) {
            log.warn("更新分类失败 - 分类不存在: id={}", id);
            throw new BusinessException(404, "分类不存在");
        }
        if (req.getName() != null) cat.setName(req.getName());
        if (req.getSlug() != null) {
            if (categoryMapper.selectCount(
                    new LambdaQueryWrapper<Category>().eq(Category::getSlug, req.getSlug()).ne(Category::getId, id)) > 0) {
                log.warn("更新分类失败 - slug 已存在: slug={}", req.getSlug());
                throw new BusinessException(400, "slug 已存在");
            }
            cat.setSlug(req.getSlug());
        }
        if (req.getSortOrder() != null) cat.setSortOrder(req.getSortOrder());
        categoryMapper.updateById(cat);
        log.info("更新分类成功: id={}", id);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        log.info("删除分类: id={}", id);
        if (categoryMapper.selectById(id) == null) {
            log.warn("删除分类失败 - 分类不存在: id={}", id);
            throw new BusinessException(404, "分类不存在");
        }
        if (articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getCategoryId, id)) > 0) {
            log.warn("删除分类失败 - 该分类下存在文章: id={}", id);
            throw new BusinessException(400, "该分类下存在文章，无法删除");
        }
        categoryMapper.deleteById(id);
        log.info("删除分类成功: id={}", id);
    }
}
