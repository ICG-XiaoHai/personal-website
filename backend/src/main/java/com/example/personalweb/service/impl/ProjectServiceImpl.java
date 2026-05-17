package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.dto.PageResult;
import com.example.personalweb.dto.ProjectRequest;
import com.example.personalweb.entity.Project;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.ProjectMapper;
import com.example.personalweb.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 作品项目服务实现类
 * <p>
 * 实现作品/项目的增删改查操作，支持前台已启用项目的展示
 * 以及后台完整的项目管理功能。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;

    @Override
    public List<Project> getPublicList(Integer size) {
        log.info("获取公开项目列表: size={}", size);
        if (size == null || size <= 0) size = 10;
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getEnabled, 1).orderByDesc(Project::getSortWeight).last("LIMIT " + size);
        List<Project> projects = projectMapper.selectList(wrapper);
        log.info("获取公开项目列表成功: 返回{}条记录", projects.size());
        return projects;
    }

    @Override
    public PageResult<Project> getAdminList(int page, int size) {
        log.info("分页获取项目管理列表: page={}, size={}", page, size);
        Page<Project> pageResult = projectMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Project>().orderByDesc(Project::getSortWeight));

        PageResult<Project> result = new PageResult<>();
        result.setRecords(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        result.setPage(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        log.info("分页获取项目管理列表成功: 返回{}条记录, 共{}条", result.getRecords().size(), result.getTotal());
        return result;
    }

    @Override
    public Project getById(Integer id) {
        log.info("获取项目详情: id={}", id);
        Project project = projectMapper.selectById(id);
        if (project == null) {
            log.warn("获取项目详情失败 - 项目不存在: id={}", id);
            throw new BusinessException(404, "作品不存在");
        }
        log.info("获取项目详情成功: id={}", id);
        return project;
    }

    @Override
    @Transactional
    public Integer create(ProjectRequest req) {
        log.info("创建项目: name={}", req.getName());
        Project project = new Project();
        project.setName(req.getName());
        project.setCoverImage(req.getCoverImage());
        project.setDescription(req.getDescription());
        project.setTechStack(req.getTechStack());
        project.setProjectUrl(req.getProjectUrl());
        project.setSourceUrl(req.getSourceUrl());
        project.setSortWeight(req.getSortWeight() != null ? req.getSortWeight() : 0);
        project.setEnabled(req.getEnabled() != null && req.getEnabled() ? 1 : 1);
        projectMapper.insert(project);
        log.info("创建项目成功: id={}, name={}", project.getId(), req.getName());
        return project.getId();
    }

    @Override
    @Transactional
    public void update(Integer id, ProjectRequest req) {
        log.info("更新项目: id={}, name={}", id, req.getName());
        Project project = projectMapper.selectById(id);
        if (project == null) {
            log.warn("更新项目失败 - 项目不存在: id={}", id);
            throw new BusinessException(404, "作品不存在");
        }
        if (req.getName() != null) project.setName(req.getName());
        if (req.getCoverImage() != null) project.setCoverImage(req.getCoverImage());
        if (req.getDescription() != null) project.setDescription(req.getDescription());
        if (req.getTechStack() != null) project.setTechStack(req.getTechStack());
        if (req.getProjectUrl() != null) project.setProjectUrl(req.getProjectUrl());
        if (req.getSourceUrl() != null) project.setSourceUrl(req.getSourceUrl());
        if (req.getSortWeight() != null) project.setSortWeight(req.getSortWeight());
        if (req.getEnabled() != null) project.setEnabled(req.getEnabled() ? 1 : 0);
        projectMapper.updateById(project);
        log.info("更新项目成功: id={}", id);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        log.info("删除项目: id={}", id);
        if (projectMapper.selectById(id) == null) {
            log.warn("删除项目失败 - 项目不存在: id={}", id);
            throw new BusinessException(404, "作品不存在");
        }
        projectMapper.deleteById(id);
        log.info("删除项目成功: id={}", id);
    }
}
