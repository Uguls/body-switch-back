package com.centreal.bodyswitch.domain.notice.repository;

import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import com.centreal.bodyswitch.domain.notice.entity.Notice;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import com.querydsl.jpa.impl.JPAQuery;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
                .orderBy(notice.id.desc())
                .fetch();

        // PageableExecutionUtils 사용으로 불필요한 COUNT 쿼리 방지
        JPAQuery<Long> countQuery = queryFactory
                .select(notice.count())
                .from(notice);

        return PageableExecutionUtils.getPage(noticeList, pageable, countQuery::fetchOne);
    }

    @Override
    public Page<Notice> findNoticesWithKeyword(NoticeFindCondition condition, Pageable pageable) {

        List<Notice> noticeList = queryFactory
                .selectFrom(notice)
                .where(
                        keywordContains(condition.getKeyword()),
                        dateBetween(condition.getStartDate(), condition.getEndDate())
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(notice.id.desc())
                .fetch();

        // PageableExecutionUtils 사용으로 불필요한 COUNT 쿼리 방지
        JPAQuery<Long> countQuery = queryFactory
                .select(notice.count())
                .from(notice)
                .where(
                        keywordContains(condition.getKeyword()),
                        dateBetween(condition.getStartDate(), condition.getEndDate())
                );

        return PageableExecutionUtils.getPage(noticeList, pageable, countQuery::fetchOne);
    }

    @Override
    public Optional<Notice> findNotice(Long id) {
        return Optional.ofNullable(queryFactory
                .selectFrom(notice)
                .where(notice.id.eq(id))
                .fetchOne()
        );
    }

    private BooleanExpression keywordContains(String keyword) {
        return StringUtils.hasText(keyword) ? notice.title.contains(keyword).or(notice.content.contains(keyword)) : null;
    }

    private BooleanExpression dateBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return notice.createdAt.between(startDate, endDate);
        }
        return null;
    }
}
