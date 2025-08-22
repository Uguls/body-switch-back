package com.centreal.bodyswitch.domain.event.repository;

import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.request.EventFindCondition;
import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.centreal.bodyswitch.domain.event.dto.response.QEventNavigationResponse;
import com.centreal.bodyswitch.domain.event.entity.Event;
import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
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

import static com.centreal.bodyswitch.domain.event.entity.QEvent.event;
import static com.centreal.bodyswitch.domain.notice.entity.QNotice.notice;

public class EventRepositoryImpl implements EventRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    public EventRepositoryImpl(EntityManager em) {
        this.queryFactory = new JPAQueryFactory(em);
    }

    @Override
    public Page<Event> findEvents(EventStatus status, Pageable pageable) {

        List<Event> eventList = queryFactory
                .selectFrom(event)
                .where(event.status.eq(status))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(event.id.desc())
                .fetch();

        // PageableExecutionUtils 사용으로 불필요한 COUNT 쿼리 방지
        JPAQuery<Long> countQuery = queryFactory
                .select(event.count())
                .from(event)
                .where(event.status.eq(status));

        return PageableExecutionUtils.getPage(eventList, pageable, countQuery::fetchOne);
    }

    @Override
    public Page<Event> findEventsWithCondition(EventFindCondition condition, Pageable pageable) {
        List<Event> eventList = queryFactory
                .selectFrom(event)
                .where(
                        keywordContains(condition.getKeyword()),
                        dateBetween(condition.getStartDate(), condition.getEndDate()),
                        status(condition.getStatus())
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(event.id.desc())
                .fetch();

        // PageableExecutionUtils 사용으로 불필요한 COUNT 쿼리 방지
        JPAQuery<Long> countQuery = queryFactory
                .select(event.count())
                .from(event)
                .where(
                        keywordContains(condition.getKeyword()),
                        dateBetween(condition.getStartDate(), condition.getEndDate())
                );

        return PageableExecutionUtils.getPage(eventList, pageable, countQuery::fetchOne);
    }

    @Override
    public EventNavigationResponse findPreviousEvent(LocalDate startDate, EventStatus status) {

        if (startDate == null || status == null) {
            return null;
        }

        return queryFactory
                .select(new QEventNavigationResponse(
                        event.id,
                        event.title,
                        event.content,
                        event.imageUrl
                ))
                .from(event)
                .where(
                        event.startDate.lt(startDate),
                        event.status.eq(status)
                )
                .orderBy(event.startDate.desc())
                .limit(1)
                .fetchOne();
    }

    @Override
    public List<Event> findUpComingAndProcessingEvent() {
        return queryFactory.
                selectFrom(event)
                .where(
                        event.status.ne(EventStatus.EXPIRED),
                        event.status.eq(EventStatus.UPCOMING).or(event.status.eq(EventStatus.IN_PROGRESS))
                )
                .fetch();
    }

    private BooleanExpression keywordContains(String keyword) {
        return StringUtils.hasText(keyword) ? event.title.contains(keyword).or(event.content.contains(keyword)).or(event.subTitle.contains(keyword)) : null;
    }

    private BooleanExpression status(EventStatus status) {
        if (status != null) {
            return event.status.eq(status);
        }
        return null;
    }

    private BooleanExpression dateBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return event.createdAt.between(startDate, endDate);
        }
        return null;
    }
}
