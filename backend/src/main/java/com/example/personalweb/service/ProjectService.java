package com.example.personalweb.service;

import com.example.personalweb.dto.PageResult;
import com.example.personalweb.dto.ProjectRequest;
import com.example.personalweb.entity.Project;
import java.util.List;

/**
 * 作品项目服务接口
 * <p>
 * 提供作品/项目的增删改查操作，支持前台已启用项目的展示
 * 以及后台完整的项目管理功能。
 */
public interface ProjectService {

    /**
     * 获取公开的项目列表（前台展示）
     *
     * @param size 返回数量
     * @return 项目列表
     */
    List<Project> getPublicList(Integer size);

    /**
     * 分页获取项目管理列表（后台）
     *
     * @param page 页码
     * @param size 每页条数
     * @return 项目分页数据
     */
    PageResult<Project> getAdminList(int page, int size);

    /**
     * 根据ID获取项目详情
     *
     * @param id 项目ID
     * @return 项目实体
     */
    Project getById(Integer id);

    /**
     * 创建新项目
     *
     * @param req 项目创建请求
     * @return 新项目ID
     */
    Integer create(ProjectRequest req);

    /**
     * 更新项目信息
     *
     * @param id  项目ID
     * @param req 项目更新请求
     */
    void update(Integer id, ProjectRequest req);

    /**
     * 删除项目
     *
     * @param id 项目ID
     */
    void delete(Integer id);
}
