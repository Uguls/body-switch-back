package com.centreal.bodyswitch.domain.event.controller;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.request.CreateEventRequest;
import com.centreal.bodyswitch.domain.event.dto.request.EventFindCondition;
import com.centreal.bodyswitch.domain.event.dto.request.UpdateEventRequest;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventListResponse;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.event.service.EventService;
import com.centreal.bodyswitch.domain.event.dto.response.CreateEventResponse;
import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import com.centreal.bodyswitch.domain.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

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

    @GetMapping("/search")
    public ResponseEntity<FindEventListResponse> findEventListWithCondition(
            @ModelAttribute EventFindCondition condition,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        FindEventListResponse response = eventService.findEventListWithCondition(condition, page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindEventResponse> findEvent(
            @PathVariable(name = "id") Long id
    ) {
        FindEventResponse response = eventService.findEvent(id);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    public ResponseEntity<CreateEventResponse> createEvent(
            @RequestBody CreateEventRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        CreateEventResponse response = eventService.createEvent(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(value = "/upload/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadImage(
            @PathVariable(name = "id") Long id,
            @RequestParam MultipartFile image
    ) throws IOException {
        eventService.uploadImage(id, image);
        return ResponseEntity.ok("이미지 업로드에 성공하였습니다.");
    }

    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> getEventImage(
            @PathVariable String filename
    ) {
        try {
            Resource resource = eventService.loadEventImage(filename);

            String contentType = getContentType(filename);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateEvent(
            @PathVariable Long id,
            @RequestBody UpdateEventRequest request
    ) {
        eventService.updateEvent(id, request);
        return ResponseEntity.ok("이벤트가 수정되었습니다.");
    }

    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> updateEventImage(
            @PathVariable Long id,
            @RequestParam MultipartFile image
    ) throws IOException {
        eventService.updateEventImage(id, image);
        return ResponseEntity.ok("이미지가 수정되었습니다.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvent(
            @PathVariable Long id
    ) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok("이벤트 삭제에 성공하였습니다.");
    }

    private String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "webp":
                return "image/webp";
            default:
                return "application/octet-stream";
        }
    }

}
