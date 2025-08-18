package com.centreal.bodyswitch.domain.inquire.dto.response;

import com.centreal.bodyswitch.domain.inquire.constant.InquireStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FindInquireResponse {
    private Long id;
    private String company;
    private String phoneNumber;
    private LocalDate createdAt;
    private String position;
    private String email;
    private String name;
    private InquireStatus status;
    private String content;

}
