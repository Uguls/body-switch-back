package com.centreal.bodyswitch.domain.inquire.controller;

import com.centreal.bodyswitch.domain.inquire.dto.request.ChangeStatusRequest;
import com.centreal.bodyswitch.domain.inquire.dto.request.InquireFindCondition;
import com.centreal.bodyswitch.domain.inquire.dto.request.SaveInquireRequest;
import com.centreal.bodyswitch.domain.inquire.dto.response.FindInquireListResponse;
import com.centreal.bodyswitch.domain.inquire.dto.response.FindInquireResponse;
import com.centreal.bodyswitch.domain.inquire.service.InquireService;
import com.centreal.bodyswitch.common.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/inquiries")
public class InquireController {

    private final InquireService inquireService;

    @PostMapping
    public ResponseEntity<String> submitInquire(@Valid @RequestBody SaveInquireRequest request) {
        inquireService.createInquire(request);
        return ResponseEntity.ok("성공적으로 문의를 남겼습니다.");
    }

    @GetMapping("/")
    public ResponseEntity<FindInquireListResponse> findInquiresList(
            @ModelAttribute InquireFindCondition condition,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        FindInquireListResponse inquireResponse = inquireService.findInquiresList(condition, page, size);

        return ResponseEntity.ok(inquireResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindInquireResponse> findInquire(
            @PathVariable(name = "id") Long id
    ) {
        FindInquireResponse response = inquireService.findInquire(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/change-status")
    public ResponseEntity<String> changeStatus(
            @PathVariable(name = "id") Long id,
            @RequestBody ChangeStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        inquireService.changeStatus(id, request.getStatus(), user);

        return ResponseEntity.ok("성공적으로 변경되었습니다.");
    }

}
