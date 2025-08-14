package com.centreal.bodyswitch.domain.inquire.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveInquireRequest {

    private String name;
    private String company;
    private String position;
    private String number;
    private String phoneNumber;
    private String email;
    private String content;
}