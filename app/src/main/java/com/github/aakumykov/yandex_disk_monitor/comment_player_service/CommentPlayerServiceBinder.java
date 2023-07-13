package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

public class CommentPlayerServiceBinder extends android.os.Binder {

    private CommentPlayerService mCommentPlayerService;


    public CommentPlayerServiceBinder(CommentPlayerService commentPlayerService) {
        mCommentPlayerService = commentPlayerService;
    }


    public CommentPlayerService getCommentPlayerService() {
        return mCommentPlayerService;
    }


    public void release() {
        mCommentPlayerService = null;
    }
}
