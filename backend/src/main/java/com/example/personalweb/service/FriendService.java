package com.example.personalweb.service;

import com.example.personalweb.entity.Friend;

import java.util.List;

public interface FriendService {
    List<Friend> getPublicList();
    List<Friend> getAdminList(int page, int size);
    Friend getById(Integer id);
    Integer create(Friend friend);
    void update(Integer id, Friend friend);
    void delete(Integer id);
}