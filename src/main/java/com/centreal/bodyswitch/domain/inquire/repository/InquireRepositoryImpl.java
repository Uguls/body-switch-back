package com.centreal.bodyswitch.domain.inquire.repository;

import com.centreal.bodyswitch.domain.inquire.constant.InquireStatus;
import com.centreal.bodyswitch.domain.inquire.dto.request.InquireFindCondition;
import com.centreal.bodyswitch.domain.inquire.entity.Inquire;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.util.StringUtils;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.centreal.bodyswitch.domain.inquire.entity.QInquire.inquire;

public class InquireRepositoryImpl implements InquireRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    public InquireRepositoryImpl(EntityManager em) {
        this.queryFactory = new JPAQueryFactory(em);
    }

    @Override
    public Page<Inquire> findInquires(InquireFindCondition condition, Pageable pageable) {
        List<Inquire> content = queryFactory
                .selectFrom(inquire)
                .where(
                        keywordContains(condition.getKeyword()),
                        statusEq(condition.getStatus()),
                        dateBetween(condition.getStartDate(), condition.getEndDate())
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(inquire.createdAt.desc())
                .fetch();

        JPAQuery<Long> countQuery = queryFactory
                .select(inquire.count())
                .from(inquire)
                .where(
                        keywordContains(condition.getKeyword()),
                        statusEq(condition.getStatus()),
                        dateBetween(condition.getStartDate(), condition.getEndDate())
                );

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Optional<Inquire> findInquireById(Long id) {

        Inquire result = queryFactory
                .selectFrom(inquire)
                .where(inquire.id.eq(id))
                .limit(1)
                .fetchOne();

        return Optional.ofNullable(result);
    }

    private BooleanExpression keywordContains(String keyword) {
        return StringUtils.hasText(keyword) ? inquire.company.contains(keyword).or(inquire.name.contains(keyword)) : null;
    }

    private BooleanExpression statusEq(InquireStatus status) {
        return status != null ? inquire.status.eq(status) : null;
    }

    private BooleanExpression dateBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return inquire.createdAt.between(startDate, endDate);
        }
        return null;
    }

}
