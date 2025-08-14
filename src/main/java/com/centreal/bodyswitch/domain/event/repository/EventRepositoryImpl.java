package com.centreal.bodyswitch.domain.event.repository;

import com.centreal.bodyswitch.domain.event.constant.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.event.dto.response.QFindEventResponse;
import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.centreal.bodyswitch.domain.event.dto.response.QEventNavigationResponse;
import com.centreal.bodyswitch.domain.event.entity.Event;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static com.centreal.bodyswitch.domain.event.entity.QEvent.event;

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
                .orderBy(event.startDate.asc())
                .fetch();

        Long total = queryFactory
                .select(event.count())
                .from(event)
                .where(event.status.eq(status))
                .fetchOne();

        return new PageImpl<>(eventList, pageable, total != null ? total : 0L);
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
                        event.content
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
}
