package com.centreal.bodyswitch.domain.event.repository;

import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.request.EventFindCondition;
import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.centreal.bodyswitch.domain.event.entity.Event;
import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

public interface EventRepositoryCustom {
    Page<Event> findEvents(EventStatus status, Pageable pageable);

    EventNavigationResponse findPreviousEvent(LocalDate startDate, EventStatus status);

    List<Event> findUpComingAndProcessingEvent();

    Page<Event> findEventsWithCondition(EventFindCondition condition, Pageable pageable);
}
