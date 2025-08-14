package com.centreal.bodyswitch.domain.notice.repository;

import com.centreal.bodyswitch.domain.notice.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface NoticeRepositoryCustom {
    Page<Notice> findNotices(Pageable pageable);

    Notice findNotice(Long id);
}
