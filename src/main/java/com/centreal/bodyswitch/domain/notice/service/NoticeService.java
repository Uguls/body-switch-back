package com.centreal.bodyswitch.domain.notice.service;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.domain.notice.constants.NoticeExceptionCode;
import com.centreal.bodyswitch.domain.notice.dto.request.CreateNoticeRequest;
import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeListResponse;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeResponse;
import com.centreal.bodyswitch.domain.notice.entity.Notice;
import com.centreal.bodyswitch.domain.notice.exception.NoticeException;
import com.centreal.bodyswitch.domain.notice.repository.NoticeRepository;
import com.centreal.bodyswitch.common.audit.AuditAction;
import com.centreal.bodyswitch.common.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final AuditLogService auditLogService;

    public FindNoticeListResponse findNoticeList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Notice> notices = noticeRepository.findNotices(pageable);

        return FindNoticeListResponse.from(notices);

    }

    @Transactional
    public FindNoticeResponse findNotice(Long id) {
        Notice notice = noticeRepository.findNotice(id).orElseThrow(() -> new NoticeException(NoticeExceptionCode.NOTICE_NOT_FOUND));
        notice.increaseViewCount();
        FindNoticeResponse findNoticeResponse = FindNoticeResponse.builder()
                .title(notice.getTitle())
                .content(notice.getContent())
                .createdAt(notice.getCreatedAt())
                .build();
        return findNoticeResponse;
    }

    public FindNoticeListResponse findKeywordNoticeList(NoticeFindCondition condition, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Notice> notices = noticeRepository.findNoticesWithKeyword(condition, pageable);

        return FindNoticeListResponse.from(notices);
    }

    @Transactional
    public void createNotice(CreateNoticeRequest request, CustomUserDetails user) {
        String username = user.getAdmin().getUsername();

        Notice notice = Notice.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(username)
                .build();

        Notice saved = noticeRepository.save(notice);

        // 감사 로그 기록
        auditLogService.logAction(
                AuditAction.NOTICE_CREATED,
                "NOTICE",
                saved.getId().toString(),
                user,
                String.format("공지사항 생성: %s", request.getTitle())
        );
    }

    public void deleteNotice(Long id) {
        noticeRepository.deleteById(id);
    }

    @Transactional
    public void editNotice(Long id, CreateNoticeRequest request) {
        Notice notice = noticeRepository.findNotice(id).orElseThrow(() -> new NoticeException(NoticeExceptionCode.NOTICE_NOT_FOUND));
        notice.updateNotice(
                request.getTitle(),
                request.getContent()
        );
    }
}
