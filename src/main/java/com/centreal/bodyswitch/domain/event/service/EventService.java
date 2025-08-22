package com.centreal.bodyswitch.domain.event.service;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.domain.event.constants.EventExceptionCode;
import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import com.centreal.bodyswitch.domain.event.dto.request.CreateEventRequest;
import com.centreal.bodyswitch.domain.event.dto.request.EventFindCondition;
import com.centreal.bodyswitch.domain.event.dto.request.UpdateEventRequest;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventListResponse;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.centreal.bodyswitch.domain.event.entity.Event;
import com.centreal.bodyswitch.domain.event.exception.EventException;
import com.centreal.bodyswitch.domain.event.repository.EventRepository;
import com.centreal.bodyswitch.domain.event.dto.response.CreateEventResponse;
import com.centreal.bodyswitch.common.service.ImageOptimizationService;
import com.centreal.bodyswitch.common.audit.AuditAction;
import com.centreal.bodyswitch.common.audit.AuditLogService;
import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {
    @Value("$file.upload-dir:uploads}")
    private String uploadDir;

    private final EventRepository eventRepository;
    private final ImageOptimizationService imageOptimizationService;
    private final AuditLogService auditLogService;

    public FindEventListResponse findEventList(EventStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findEvents(status, pageable);

        return FindEventListResponse.from(events);
    }

    @Transactional
    public FindEventResponse findEvent(Long id) {

        Event event = eventRepository.findById(id).orElseThrow(() -> new RuntimeException(""));

        event.increaseViewCount();

        EventNavigationResponse previousEvent = eventRepository.findPreviousEvent(event.getStartDate(), event.getStatus());

        return new FindEventResponse(
                event.getTitle(),
                event.getContent(),
                event.getSubTitle(),
                event.getImageUrl(),
                event.getCreatedAt(),
                event.getStatus(),
                event.getStartDate(),
                event.getEndDate(),
                previousEvent
        );
    }

    @Transactional
    public CreateEventResponse createEvent(CreateEventRequest request, CustomUserDetails user) {
        String username = user.getAdmin().getUsername();

        Event event = Event.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .subTitle(request.getSubTitle())
                .author(username)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        event.checkStatus(request.getStartDate(), request.getEndDate());

        Event save = eventRepository.save(event);

        // 감사 로그 기록
        auditLogService.logAction(
                AuditAction.EVENT_CREATED,
                "EVENT",
                save.getId().toString(),
                user,
                String.format("이벤트 생성: %s (기간: %s ~ %s)", 
                        request.getTitle(), request.getStartDate(), request.getEndDate())
        );

        CreateEventResponse response = CreateEventResponse.builder()
                .id(save.getId())
                .build();

        return response;
    }

    @Transactional
    public void uploadImage(Long id, MultipartFile image) throws IOException {

        Event event = eventRepository.findById(id).orElseThrow(() -> new EventException(EventExceptionCode.EVENT_NOT_FOUND));

        validateImageFile(image);

        byte[] thumbnailImage = imageOptimizationService.createThumbnail(image);

        String thumbnailUrl = saveOptimizedImageFile(thumbnailImage, image.getOriginalFilename(), true);

        event.updateImageUrl(thumbnailUrl);
    }

    @Transactional
    public void updateEvent(Long id, UpdateEventRequest request)
    {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventException(EventExceptionCode.EVENT_NOT_FOUND));

        event.updateEvent(
                request.getTitle(),
                request.getSubTitle(),
                request.getContent(),
                request.getStartDate(),
                request.getEndDate()
        );

        if (Boolean.TRUE.equals(request.getDeleteImage())) {
            deleteEventImageFile(event);
            event.updateImageUrl(null);
        }

        event.checkStatus(request.getStartDate(), request.getEndDate());
    }

    @Transactional
    public void updateEventImage(Long id, MultipartFile image) throws IOException {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventException(EventExceptionCode.EVENT_NOT_FOUND));

        deleteEventImageFile(event);

        validateImageFile(image);

        byte[] thumbnailImage = imageOptimizationService.createThumbnail(image);

        String thumbnailUrl = saveOptimizedImageFile(thumbnailImage, image.getOriginalFilename(), true);

        event.updateImageUrl(thumbnailUrl);
    }

    private void deleteEventImageFile(Event event) {
        if (event.getImageUrl() != null) {
            try {
                String filename = event.getImageUrl().substring(
                        event.getImageUrl().lastIndexOf("/") + 1
                );

                Path filePath = Paths.get("uploads/events").resolve(filename);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                System.err.println("파일 삭제 실패: " + e.getMessage());
            }
        }
    }

    private void validateImageFile(MultipartFile image) throws IOException {
        if (image.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어있습니다.");
        }

        String originalFilename = StringUtils.cleanPath(image.getOriginalFilename());
        if (originalFilename.contains("..")) {
            throw new IllegalArgumentException("파일이 비어있습니다.");
        }

        if (!isImageFile(image)) {
            throw new IllegalArgumentException("이미지 파일만 업로드 가능합니다.");
        }
    }

    private String saveImageFile(MultipartFile file) throws IOException {
        String uploadDir = "uploads/events";
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String filename = UUID.randomUUID() + getFileExtension(file.getOriginalFilename());
        Path targetLocation = uploadPath.resolve(filename);

        Files.copy(file.getInputStream(), targetLocation,
                StandardCopyOption.REPLACE_EXISTING);

        return "http://localhost:8080/event/images/" + filename;
    }

    private String saveOptimizedImageFile(byte[] imageBytes, String originalFilename, boolean isThumbnail) throws IOException {
        String uploadDir = "uploads/events";
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String filename = UUID.randomUUID() + "_" + (isThumbnail ? "thumb" : "optimized") + ".jpg";
        Path targetLocation = uploadPath.resolve(filename);

        Files.write(targetLocation, imageBytes);

        return "http://localhost:8080/event/images/" + filename;
    }

    public Resource loadEventImage(String filename) {
        try {
            if (filename.contains("..") || filename.contains("/") ||
                    filename.contains("\\")) {
                throw new IllegalArgumentException("잘못된 파일명입니다.");
            }

            String uploadDir = "uploads/events";
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new EventException(EventExceptionCode.IMAGE_NOT_FOUND);
            }

            return resource;

        } catch (MalformedURLException e) {
            throw new EventException(EventExceptionCode.INVALID_FILE_PATH);
        }
    }

    private boolean isImageFile(MultipartFile image) {
        String contentType = image.getContentType();
        return contentType != null && contentType.startsWith("image/");
    }

    private String getFileExtension(String filename) {
        return filename.substring(filename.lastIndexOf("."));
    }

    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventException(EventExceptionCode.EVENT_NOT_FOUND));
        eventRepository.delete(event);
    }

    public FindEventListResponse findEventListWithCondition(EventFindCondition condition, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findEventsWithCondition(condition, pageable);

        return FindEventListResponse.from(events);
    }

}
