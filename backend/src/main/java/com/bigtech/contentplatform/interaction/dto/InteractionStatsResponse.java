package com.bigtech.contentplatform.interaction.dto;

public class InteractionStatsResponse {
    private Long contentId;
    private long likeCount;
    private long favoriteCount;
    private long commentCount;
    private boolean likedByMe;
    private boolean favoritedByMe;

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(long likeCount) {
        this.likeCount = likeCount;
    }

    public long getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(long favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(long commentCount) {
        this.commentCount = commentCount;
    }

    public boolean isLikedByMe() {
        return likedByMe;
    }

    public void setLikedByMe(boolean likedByMe) {
        this.likedByMe = likedByMe;
    }

    public boolean isFavoritedByMe() {
        return favoritedByMe;
    }

    public void setFavoritedByMe(boolean favoritedByMe) {
        this.favoritedByMe = favoritedByMe;
    }
}

