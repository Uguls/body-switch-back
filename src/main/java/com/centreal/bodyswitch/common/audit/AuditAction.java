package com.centreal.bodyswitch.common.audit;

public enum AuditAction {
    // 이벤트 관련
    EVENT_CREATED("이벤트 생성"),
    EVENT_UPDATED("이벤트 수정"),
    EVENT_DELETED("이벤트 삭제"),
    EVENT_IMAGE_UPLOADED("이벤트 이미지 업로드"),
    EVENT_IMAGE_UPDATED("이벤트 이미지 수정"),
    
    // 공지사항 관련
    NOTICE_CREATED("공지사항 생성"),
    NOTICE_UPDATED("공지사항 수정"),
    NOTICE_DELETED("공지사항 삭제"),
    
    // 문의사항 관련
    INQUIRY_STATUS_CHANGED("문의사항 상태 변경"),
    
    // 관리자 관련
    ADMIN_LOGIN("관리자 로그인"),
    ADMIN_LOGOUT("관리자 로그아웃"),
    ADMIN_CREATED("관리자 생성");

    private final String description;

    AuditAction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}