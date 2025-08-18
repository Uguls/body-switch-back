package com.centreal.bodyswitch.domain.inquire.repository;

import com.centreal.bodyswitch.domain.inquire.dto.request.InquireFindCondition;
import com.centreal.bodyswitch.domain.inquire.entity.Inquire;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;

import java.util.Optional;


public interface InquireRepositoryCustom {
    Page<Inquire> findInquires(InquireFindCondition condition, Pageable pageable);

    Optional<Inquire> findInquireById(Long id);
}
