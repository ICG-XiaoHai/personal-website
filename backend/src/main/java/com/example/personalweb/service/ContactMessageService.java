package com.example.personalweb.service;

import com.example.personalweb.dto.MessageReviewRequest;
import com.example.personalweb.dto.PageResult;
import com.example.personalweb.entity.ContactMessage;

/**
 * 联系留言服务接口
 * <p>
 * 提供访客留言的提交、审核、查询和删除功能。
 * 留言需经过审核流程（待审核 -> 已通过/已拒绝）。
 */
public interface ContactMessageService {

    /**
     * 提交留言（前台访客）
     *
     * @param name    访客昵称
     * @param email   访客邮箱
     * @param content 留言内容
     * @param ip      访客IP地址
     */
    void submitMessage(String name, String email, String content, String ip);

    /**
     * 分页获取留言管理列表（后台）
     *
     * @param page   页码
     * @param size   每页条数
     * @param status 留言状态（可选，null 表示全部）
     * @return 分页留言列表
     */
    PageResult<ContactMessage> getAdminList(int page, int size, Integer status);

    /**
     * 审核留言（通过/拒绝/回复）
     *
     * @param id  留言ID
     * @param req 审核请求（状态、回复内容）
     */
    void review(Integer id, MessageReviewRequest req);

    /**
     * 分页获取已审核通过的留言（前台展示用）
     *
     * @param page 页码
     * @param size 每页条数
     * @return 分页留言列表
     */
    PageResult<ContactMessage> getApprovedList(int page, int size);

    /**
     * 删除留言
     *
     * @param id 留言ID
     */
    void delete(Integer id);
}
