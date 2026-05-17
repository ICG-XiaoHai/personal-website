package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.dto.MessageReviewRequest;
import com.example.personalweb.dto.PageResult;
import com.example.personalweb.entity.ContactMessage;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.ContactMessageMapper;
import com.example.personalweb.service.ContactMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 联系留言服务实现类
 * <p>
 * 实现访客留言的提交、审核、查询和删除功能。
 * 留言需经过审核流程（待审核 -> 已通过/已拒绝），
 * 审核时可附带回复内容。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContactMessageServiceImpl implements ContactMessageService {

    private final ContactMessageMapper contactMessageMapper;

    @Override
    public PageResult<ContactMessage> getApprovedList(int page, int size) {
        log.info("前台获取已审核留言列表: page={}, size={}", page, size);
        LambdaQueryWrapper<ContactMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContactMessage::getStatus, 1);
        wrapper.orderByDesc(ContactMessage::getCreatedAt);
        Page<ContactMessage> pageResult = contactMessageMapper.selectPage(new Page<>(page, size), wrapper);

        PageResult<ContactMessage> result = new PageResult<>();
        result.setRecords(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        result.setPage(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        log.info("前台获取已审核留言列表成功: 返回{}条记录, 共{}条", result.getRecords().size(), result.getTotal());
        return result;
    }

    @Override
    @Transactional
    public void submitMessage(String name, String email, String content, String ip) {
        log.info("提交留言: name={}, email={}, ip={}", name, email, ip);
        ContactMessage msg = new ContactMessage();
        msg.setName(name);
        msg.setEmail(email);
        msg.setContent(content);
        msg.setIpAddress(ip);
        contactMessageMapper.insert(msg);
        log.info("提交留言成功: id={}, name={}", msg.getId(), name);
    }

    @Override
    public PageResult<ContactMessage> getAdminList(int page, int size, Integer status) {
        log.info("分页获取留言管理列表: page={}, size={}, status={}", page, size, status);
        LambdaQueryWrapper<ContactMessage> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ContactMessage::getStatus, status);
        }
        wrapper.orderByDesc(ContactMessage::getCreatedAt);
        Page<ContactMessage> pageResult = contactMessageMapper.selectPage(new Page<>(page, size), wrapper);

        PageResult<ContactMessage> result = new PageResult<>();
        result.setRecords(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        result.setPage(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        log.info("分页获取留言管理列表成功: 返回{}条记录, 共{}条", result.getRecords().size(), result.getTotal());
        return result;
    }

    @Override
    @Transactional
    public void review(Integer id, MessageReviewRequest req) {
        log.info("审核留言: id={}, status={}", id, req.getStatus());
        ContactMessage msg = contactMessageMapper.selectById(id);
        if (msg == null) {
            log.warn("审核留言失败 - 留言不存在: id={}", id);
            throw new BusinessException(404, "留言不存在");
        }
        msg.setStatus(req.getStatus());
        msg.setReplyContent(req.getReplyContent());
        if (req.getReplyContent() != null && !req.getReplyContent().isBlank()) {
            msg.setRepliedAt(LocalDateTime.now());
        }
        contactMessageMapper.updateById(msg);
        log.info("审核留言成功: id={}, status={}", id, req.getStatus());
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        log.info("删除留言: id={}", id);
        if (contactMessageMapper.selectById(id) == null) {
            log.warn("删除留言失败 - 留言不存在: id={}", id);
            throw new BusinessException(404, "留言不存在");
        }
        contactMessageMapper.deleteById(id);
        log.info("删除留言成功: id={}", id);
    }
}
