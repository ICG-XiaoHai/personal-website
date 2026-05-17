package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.dto.*;
import com.example.personalweb.entity.Article;
import com.example.personalweb.entity.Category;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.ArticleMapper;
import com.example.personalweb.mapper.CategoryMapper;
import com.example.personalweb.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章服务实现类
 * <p>
 * 实现文章相关的核心业务逻辑，包括前台已发布文章查询、
 * 文章详情浏览（含上一篇/下一篇导航）、后台文章管理（CRUD）等功能。
 * 文章支持置顶、分类关联、标签、关键词搜索、草稿/发布状态切换。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResult<ArticleVO> getPublishedList(int page, int size, Integer categoryId, String tag, String keyword) {
        log.info("获取已发布文章列表: page={}, size={}, categoryId={}, tag={}, keyword={}", page, size, categoryId, tag, keyword);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(tag)) {
            wrapper.like(Article::getTags, tag);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword).or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getIsTop).orderByDesc(Article::getPublishedAt);

        Page<Article> pageResult = articleMapper.selectPage(new Page<>(page, size), wrapper);
        List<ArticleVO> records = pageResult.getRecords().stream().map(this::toVO).collect(Collectors.toList());

        PageResult<ArticleVO> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(pageResult.getTotal());
        result.setPage(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        log.info("获取已发布文章列表成功: 返回{}条记录, 共{}条", records.size(), pageResult.getTotal());
        return result;
    }

    @Override
    public ArticleVO getDetail(Integer id) {
        log.info("获取文章详情: id={}", id);
        Article article = articleMapper.selectById(id);
        if (article == null) {
            log.warn("获取文章详情失败 - 文章不存在: id={}", id);
            throw new BusinessException(404, "文章不存在");
        }
        if (article.getStatus() != 1) {
            log.warn("获取文章详情失败 - 文章未发布: id={}, status={}", id, article.getStatus());
            throw new BusinessException(404, "文章未发布");
        }
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);
        ArticleVO vo = toVO(article);

        // prev/next
        LambdaQueryWrapper<Article> prevWrapper = new LambdaQueryWrapper<>();
        prevWrapper.eq(Article::getStatus, 1).lt(Article::getId, id).orderByDesc(Article::getId).last("LIMIT 1");
        Article prev = articleMapper.selectOne(prevWrapper);
        if (prev != null) {
            ArticleVO.ArticleNavVO nav = new ArticleVO.ArticleNavVO();
            nav.setId(prev.getId());
            nav.setTitle(prev.getTitle());
            vo.setPrevArticle(nav);
        }

        LambdaQueryWrapper<Article> nextWrapper = new LambdaQueryWrapper<>();
        nextWrapper.eq(Article::getStatus, 1).gt(Article::getId, id).orderByAsc(Article::getId).last("LIMIT 1");
        Article next = articleMapper.selectOne(nextWrapper);
        if (next != null) {
            ArticleVO.ArticleNavVO nav = new ArticleVO.ArticleNavVO();
            nav.setId(next.getId());
            nav.setTitle(next.getTitle());
            vo.setNextArticle(nav);
        }

        log.info("获取文章详情成功: id={}, title={}", id, article.getTitle());
        return vo;
    }

    @Override
    public PageResult<ArticleVO> getAdminList(int page, int size, Integer status, String keyword) {
        log.info("分页获取文章管理列表: page={}, size={}, status={}, keyword={}", page, size, status, keyword);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Article::getTitle, keyword);
        }
        wrapper.orderByDesc(Article::getCreatedAt);

        Page<Article> pageResult = articleMapper.selectPage(new Page<>(page, size), wrapper);
        List<ArticleVO> records = pageResult.getRecords().stream().map(this::toVO).collect(Collectors.toList());

        PageResult<ArticleVO> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(pageResult.getTotal());
        result.setPage(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        log.info("分页获取文章管理列表成功: 返回{}条记录, 共{}条", records.size(), pageResult.getTotal());
        return result;
    }

    @Override
    public ArticleVO getAdminDetail(Integer id) {
        log.info("获取文章管理详情: id={}", id);
        Article article = articleMapper.selectById(id);
        if (article == null) {
            log.warn("获取文章管理详情失败 - 文章不存在: id={}", id);
            throw new BusinessException(404, "文章不存在");
        }
        log.info("获取文章管理详情成功: id={}", id);
        return toVO(article);
    }

    @Override
    @Transactional
    public Integer create(ArticleRequest req) {
        log.info("创建文章: title={}, categoryId={}, status={}", req.getTitle(), req.getCategoryId(), req.getStatus());
        Article article = new Article();
        article.setTitle(req.getTitle());
        article.setSummary(req.getSummary());
        article.setContent(req.getContent());
        article.setCoverImage(req.getCoverImage());
        article.setStatus(req.getStatus() != null ? req.getStatus() : 0);
        article.setCategoryId(req.getCategoryId());
        article.setTags(req.getTags());
        article.setIsTop(req.getIsTop() != null && req.getIsTop() ? 1 : 0);
        if (req.getStatus() != null && req.getStatus() == 1) {
            article.setPublishedAt(LocalDateTime.now());
        }
        articleMapper.insert(article);
        log.info("创建文章成功: id={}, title={}", article.getId(), req.getTitle());
        return article.getId();
    }

    @Override
    @Transactional
    public void update(Integer id, ArticleRequest req) {
        log.info("更新文章: id={}, title={}, status={}", id, req.getTitle(), req.getStatus());
        Article article = articleMapper.selectById(id);
        if (article == null) {
            log.warn("更新文章失败 - 文章不存在: id={}", id);
            throw new BusinessException(404, "文章不存在");
        }
        if (req.getTitle() != null) article.setTitle(req.getTitle());
        if (req.getSummary() != null) article.setSummary(req.getSummary());
        if (req.getContent() != null) article.setContent(req.getContent());
        if (req.getCoverImage() != null) article.setCoverImage(req.getCoverImage());
        if (req.getStatus() != null) {
            if (article.getStatus() == 0 && req.getStatus() == 1) {
                article.setPublishedAt(LocalDateTime.now());
            }
            article.setStatus(req.getStatus());
        }
        if (req.getCategoryId() != null) article.setCategoryId(req.getCategoryId());
        if (req.getTags() != null) article.setTags(req.getTags());
        if (req.getIsTop() != null) article.setIsTop(req.getIsTop() ? 1 : 0);
        articleMapper.updateById(article);
        log.info("更新文章成功: id={}", id);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        log.info("删除文章: id={}", id);
        if (articleMapper.selectById(id) == null) {
            log.warn("删除文章失败 - 文章不存在: id={}", id);
            throw new BusinessException(404, "文章不存在");
        }
        articleMapper.deleteById(id);
        log.info("删除文章成功: id={}", id);
    }

    private ArticleVO toVO(Article article) {
        ArticleVO vo = new ArticleVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setSummary(article.getSummary());
        vo.setContent(article.getContent());
        vo.setCoverImage(article.getCoverImage());
        vo.setStatus(article.getStatus());
        vo.setCategoryId(article.getCategoryId());
        if (article.getCategoryId() != null) {
            Category cat = categoryMapper.selectById(article.getCategoryId());
            if (cat != null) vo.setCategoryName(cat.getName());
        }
        vo.setTags(article.getTags() != null ?
                Arrays.asList(article.getTags().split(",")) : Collections.emptyList());
        vo.setViewCount(article.getViewCount());
        vo.setIsTop(article.getIsTop() == 1);
        vo.setPublishedAt(article.getPublishedAt());
        vo.setCreatedAt(article.getCreatedAt());
        vo.setUpdatedAt(article.getUpdatedAt());
        return vo;
    }
}
