package com.centreal.bodyswitch.domain.notice.repository;

import com.centreal.bodyswitch.domain.notice.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long>, NoticeRepositoryCustom {
}
