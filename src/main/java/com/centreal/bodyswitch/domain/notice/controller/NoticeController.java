package com.centreal.bodyswitch.domain.notice.controller;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.domain.notice.dto.request.CreateNoticeRequest;
import com.centreal.bodyswitch.domain.notice.dto.request.NoticeFindCondition;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeListResponse;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeResponse;
import com.centreal.bodyswitch.domain.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notice")
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public ResponseEntity<FindNoticeListResponse> findNoticeList(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        FindNoticeListResponse response = noticeService.findNoticeList(page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<FindNoticeListResponse> findKeywordNoticeList(
            @ModelAttribute NoticeFindCondition condition,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        FindNoticeListResponse response = noticeService.findKeywordNoticeList(condition, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindNoticeResponse> findEvent(
            @PathVariable(name = "id") Long id
    ) {
        FindNoticeResponse response = noticeService.findNotice(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    public ResponseEntity<String> createNotice(
            @RequestBody CreateNoticeRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        noticeService.createNotice(request, user);
        return  ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotice(
            @PathVariable(name = "id") Long id
    ) {
        noticeService.deleteNotice(id);
        return  ResponseEntity.ok("공지 삭제에 성공하였습니다.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> editNotice(
            @PathVariable(name = "id") Long id,
            @RequestBody CreateNoticeRequest request
    ) {
        noticeService.editNotice(id, request);
        return  ResponseEntity.status(HttpStatus.OK).build();
    }

}