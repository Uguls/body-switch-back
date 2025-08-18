package com.centreal.bodyswitch.domain.inquire.service;

import com.centreal.bodyswitch.domain.inquire.constant.InquireStatus;
import com.centreal.bodyswitch.domain.inquire.dto.request.InquireFindCondition;
import com.centreal.bodyswitch.domain.inquire.dto.request.SaveInquireRequest;
import com.centreal.bodyswitch.domain.inquire.dto.response.FindInquireListResponse;
import com.centreal.bodyswitch.domain.inquire.dto.response.FindInquireResponse;
import com.centreal.bodyswitch.domain.inquire.entity.Inquire;
import com.centreal.bodyswitch.domain.inquire.repository.InquireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InquireService {

    private final InquireRepository inquireRepository;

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
        Inquire inquire = inquireRepository.findInquireById(id).orElseThrow(() -> new RuntimeException("inquire id not found"));
        FindInquireResponse response = FindInquireResponse.builder()
                .id(inquire.getId())
                .company(inquire.getCompany())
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
    public void changeStatus(Long id, InquireStatus status) {
        Inquire inquire = inquireRepository.findInquireById(id).orElseThrow(() -> new RuntimeException("inquire id not found"));

        inquire.changeStatus(status);
    }
}
