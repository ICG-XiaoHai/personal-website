package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.entity.Friend;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.FriendMapper;
import com.example.personalweb.service.FriendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private final FriendMapper friendMapper;

    @Override
    public List<Friend> getPublicList() {
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<Friend>()
                .eq(Friend::getEnabled, 1)
                .orderByAsc(Friend::getSortOrder);
        return friendMapper.selectList(wrapper);
    }

    @Override
    public List<Friend> getAdminList(int page, int size) {
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<Friend>()
                .orderByAsc(Friend::getSortOrder);
        Page<Friend> pageResult = friendMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.getRecords();
    }

    @Override
    public Friend getById(Integer id) {
        Friend friend = friendMapper.selectById(id);
        if (friend == null) {
            throw new BusinessException(404, "友链不存在");
        }
        return friend;
    }

    @Override
    @Transactional
    public Integer create(Friend friend) {
        log.info("创建友链: name={}", friend.getName());
        friendMapper.insert(friend);
        return friend.getId();
    }

    @Override
    @Transactional
    public void update(Integer id, Friend friend) {
        Friend existing = friendMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "友链不存在");
        }
        if (friend.getName() != null) existing.setName(friend.getName());
        if (friend.getUrl() != null) existing.setUrl(friend.getUrl());
        if (friend.getAvatar() != null) existing.setAvatar(friend.getAvatar());
        if (friend.getDescription() != null) existing.setDescription(friend.getDescription());
        if (friend.getSortOrder() != null) existing.setSortOrder(friend.getSortOrder());
        if (friend.getEnabled() != null) existing.setEnabled(friend.getEnabled());
        log.info("更新友链: id={}, name={}", id, existing.getName());
        friendMapper.updateById(existing);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Friend existing = friendMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "友链不存在");
        }
        log.info("删除友链: id={}, name={}", id, existing.getName());
        friendMapper.deleteById(id);
    }
}