package com.centreal.bodyswitch.domain.notice.repository;

import com.centreal.bodyswitch.domain.notice.entity.Notice;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static com.centreal.bodyswitch.domain.notice.entity.QNotice.notice;

public class NoticeRepositoryImpl implements NoticeRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    public NoticeRepositoryImpl(EntityManager em) {
        this.queryFactory = new JPAQueryFactory(em);
    }

    @Override
    public Page<Notice> findNotices(Pageable pageable) {

        List<Notice> noticeList = queryFactory
                .selectFrom(notice)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(notice.createdAt.desc())
                .fetch();

        Long total = queryFactory
                .select(notice.count())
                .from(notice)
                .fetchOne();

        return new PageImpl<>(noticeList, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Notice> findNoticesWithKeyword(String keyword, Pageable pageable) {

        List<Notice> noticeList = queryFactory
                .selectFrom(notice)
                .where(notice.title.containsIgnoreCase(keyword))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(notice.createdAt.desc())
                .fetch();

        Long total = queryFactory
                .select(notice.count())
                .where(notice.title.containsIgnoreCase(keyword))
                .from(notice)
                .fetchOne();

        return new PageImpl<>(noticeList, pageable, total != null ? total : 0L);
    }

    @Override
    public Notice findNotice(Long id) {
        return queryFactory
                .selectFrom(notice)
                .where(notice.id.eq(id))
                .fetchOne();
    }
}
