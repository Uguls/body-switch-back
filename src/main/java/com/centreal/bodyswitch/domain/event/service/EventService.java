package com.centreal.bodyswitch.domain.event.service;

import com.centreal.bodyswitch.domain.event.constant.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventListResponse;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.centreal.bodyswitch.domain.event.entity.Event;
import com.centreal.bodyswitch.domain.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

    public FindEventListResponse findEventList(EventStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findEvents(status, pageable);

        return FindEventListResponse.from(events);

    }

    public FindEventResponse findEvent(Long id) {

        Event event = eventRepository.findById(id).orElseThrow(() -> new RuntimeException(""));

        EventNavigationResponse previousEvent = eventRepository.findPreviousEvent(event.getStartDate(), event.getStatus());

        return new FindEventResponse(
                event.getTitle(),
                event.getContent(),
                event.getImageUrl(),
                event.getEndDate(),
                event.getCreatedAt(),
                previousEvent
        );
    }
}
