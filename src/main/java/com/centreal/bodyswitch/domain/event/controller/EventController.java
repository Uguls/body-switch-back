package com.centreal.bodyswitch.domain.event.controller;

import com.centreal.bodyswitch.domain.event.constant.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventListResponse;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.event.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<FindEventListResponse> findEventList(
            @RequestParam(name = "filter", defaultValue = "IN_PROGRESS") EventStatus status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        FindEventListResponse response = eventService.findEventList(status, page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindEventResponse> findEvent(
            @PathVariable(name = "id") Long id
    ) {
        FindEventResponse response = eventService.findEvent(id);

        return ResponseEntity.ok(response);
    }

}
