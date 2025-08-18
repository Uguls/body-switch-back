package com.centreal.bodyswitch.domain.notice.service;

import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeListResponse;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeResponse;
import com.centreal.bodyswitch.domain.notice.entity.Notice;
import com.centreal.bodyswitch.domain.notice.repository.NoticeRepository;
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

    public FindNoticeListResponse findNoticeList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Notice> notices = noticeRepository.findNotices(pageable);

        return FindNoticeListResponse.from(notices);

    }

    @Transactional
    public FindNoticeResponse findNotice(Long id) {
        Notice notice = noticeRepository.findNotice(id);
        notice.increaseViewCount();
        FindNoticeResponse findNoticeResponse = FindNoticeResponse.builder()
                .title(notice.getTitle())
                .content(notice.getContent())
                .createdAt(notice.getCreatedAt())
                .build();
        return findNoticeResponse;
    }

    public FindNoticeListResponse findKeywordNoticeList(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Notice> notices = noticeRepository.findNoticesWithKeyword(keyword, pageable);

        return FindNoticeListResponse.from(notices);
    }
}
