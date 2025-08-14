package com.centreal.bodyswitch.domain.inquire.controller;

import com.centreal.bodyswitch.domain.inquire.dto.request.SaveInquireRequest;
import com.centreal.bodyswitch.domain.inquire.service.InquireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
