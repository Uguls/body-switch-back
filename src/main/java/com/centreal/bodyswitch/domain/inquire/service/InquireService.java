package com.centreal.bodyswitch.domain.inquire.service;

import com.centreal.bodyswitch.domain.inquire.constants.InquireExceptionCode;
import com.centreal.bodyswitch.domain.inquire.constants.InquireStatus;
import com.centreal.bodyswitch.domain.inquire.dto.request.InquireFindCondition;
import com.centreal.bodyswitch.domain.inquire.dto.request.SaveInquireRequest;
import com.centreal.bodyswitch.domain.inquire.dto.response.FindInquireListResponse;
import com.centreal.bodyswitch.domain.inquire.dto.response.FindInquireResponse;
import com.centreal.bodyswitch.domain.inquire.entity.Inquire;
import com.centreal.bodyswitch.domain.inquire.exception.InquireException;
import com.centreal.bodyswitch.domain.inquire.repository.InquireRepository;
import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.common.audit.AuditAction;
import com.centreal.bodyswitch.common.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InquireService {

    private final InquireRepository inquireRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public void createInquire(SaveInquireRequest request) {
        Inquire inquire = Inquire.builder()
                .name(request.getName())
                .company(request.getCompany())
                .position(request.getPosition())
                .number(request.getNumber())
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .content(request.getContent())
                .build();

        inquireRepository.save(inquire);
    }

    public FindInquireListResponse findInquiresList(InquireFindCondition condition, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<Inquire> inquires = inquireRepository.findInquires(condition, pageable);

        return FindInquireListResponse.from(inquires);
    }

    public FindInquireResponse findInquire(Long id) {
        Inquire inquire = inquireRepository.findInquireById(id).orElseThrow(() -> new InquireException(InquireExceptionCode.INQUIRE_NOT_FOUND));
        FindInquireResponse response = FindInquireResponse.builder()
                .id(inquire.getId())
                .company(inquire.getCompany())
                .number(inquire.getNumber())
                .phoneNumber(inquire.getPhoneNumber())
                .createdAt(inquire.getCreatedAt())
                .position(inquire.getPosition())
                .email(inquire.getEmail())
                .name(inquire.getName())
                .status(inquire.getStatus())
                .content(inquire.getContent())
                .build();
        return response;
    }

    @Transactional
    public void changeStatus(Long id, InquireStatus status, CustomUserDetails user) {
        Inquire inquire = inquireRepository.findInquireById(id).orElseThrow(() -> new InquireException(InquireExceptionCode.INQUIRE_NOT_FOUND));

        InquireStatus previousStatus = inquire.getStatus();
        inquire.changeStatus(status);

        // 감사 로그 기록
        auditLogService.logAction(
                AuditAction.INQUIRY_STATUS_CHANGED,
                "INQUIRY",
                id.toString(),
                user,
                String.format("문의사항 상태 변경: %s → %s (문의자: %s)", 
                        previousStatus, status, inquire.getName())
        );
    }
}
