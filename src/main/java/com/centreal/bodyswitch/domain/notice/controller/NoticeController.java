package com.centreal.bodyswitch.domain.notice.controller;

import com.centreal.bodyswitch.domain.event.dto.response.FindEventListResponse;
import com.centreal.bodyswitch.domain.event.dto.response.FindEventResponse;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeListResponse;
import com.centreal.bodyswitch.domain.notice.dto.response.FindNoticeResponse;
import com.centreal.bodyswitch.domain.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/search/{keyword}")
    public ResponseEntity<FindNoticeListResponse> findKeywordNoticeList(
            @PathVariable(name = "keyword") String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        FindNoticeListResponse response = noticeService.findKeywordNoticeList(keyword, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindNoticeResponse> findEvent(
            @PathVariable(name = "id") Long id
    ) {
        FindNoticeResponse response = noticeService.findNotice(id);
        return ResponseEntity.ok(response);
    }

}