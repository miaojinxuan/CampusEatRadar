package com.fugs.eat.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 个人中心聚合数据：一次请求返回用户信息、收藏、最近评价与今日食签。
 */
public class UserCenterVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String roleDesc;
    private Integer credit;
    private String createTime;
    private int reviewCount;
    private int favoriteCount;
    private int pickCount;

    private List<DishCardVO> favorites = new ArrayList<>();
    private List<ReviewVO> recentReviews = new ArrayList<>();
    private List<UserNoticeVO> notices = new ArrayList<>();
    private TodayPickVO todayPick;
    private int unreadNoticeCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRoleDesc() {
        return roleDesc;
    }

    public void setRoleDesc(String roleDesc) {
        this.roleDesc = roleDesc;
    }

    public Integer getCredit() {
        return credit;
    }

    public void setCredit(Integer credit) {
        this.credit = credit;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public int getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(int favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public int getPickCount() {
        return pickCount;
    }

    public void setPickCount(int pickCount) {
        this.pickCount = pickCount;
    }

    public List<DishCardVO> getFavorites() {
        return favorites;
    }

    public void setFavorites(List<DishCardVO> favorites) {
        this.favorites = favorites;
    }

    public List<ReviewVO> getRecentReviews() {
        return recentReviews;
    }

    public void setRecentReviews(List<ReviewVO> recentReviews) {
        this.recentReviews = recentReviews;
    }

    public TodayPickVO getTodayPick() {
        return todayPick;
    }

    public void setTodayPick(TodayPickVO todayPick) {
        this.todayPick = todayPick;
    }

    public List<UserNoticeVO> getNotices() {
        return notices;
    }

    public void setNotices(List<UserNoticeVO> notices) {
        this.notices = notices;
    }

    public int getUnreadNoticeCount() {
        return unreadNoticeCount;
    }

    public void setUnreadNoticeCount(int unreadNoticeCount) {
        this.unreadNoticeCount = unreadNoticeCount;
    }
}
