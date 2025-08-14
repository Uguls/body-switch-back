package com.centreal.bodyswitch.domain.event.repository;

import com.centreal.bodyswitch.domain.event.constant.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.centreal.bodyswitch.domain.event.entity.Event;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

public interface EventRepositoryCustom {
    Page<Event> findEvents(EventStatus status, Pageable pageable);

    EventNavigationResponse findPreviousEvent(LocalDate startDate, EventStatus status);
}
