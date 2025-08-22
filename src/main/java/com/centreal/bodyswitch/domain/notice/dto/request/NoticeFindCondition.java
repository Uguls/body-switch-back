package com.centreal.bodyswitch.domain.notice.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class NoticeFindCondition {
    private String keyword;
    private LocalDate startDate;
    private LocalDate endDate;
}
