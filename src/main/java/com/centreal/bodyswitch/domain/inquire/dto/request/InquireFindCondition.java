package com.centreal.bodyswitch.domain.inquire.dto.request;

import com.centreal.bodyswitch.domain.inquire.constants.InquireStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class InquireFindCondition {
    private String keyword;
    private InquireStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
}
