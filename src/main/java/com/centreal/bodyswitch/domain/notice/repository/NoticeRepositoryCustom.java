package com.centreal.bodyswitch.domain.notice.repository;

import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import com.centreal.bodyswitch.domain.notice.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;


public interface NoticeRepositoryCustom {
    Page<Notice> findNotices(Pageable pageable);

    Page<Notice> findNoticesWithKeyword(NoticeFindCondition condition, Pageable pageable);

    Optional<Notice> findNotice(Long id);
}
