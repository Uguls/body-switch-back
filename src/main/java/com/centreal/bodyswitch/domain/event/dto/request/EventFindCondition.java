package com.centreal.bodyswitch.domain.event.dto.request;

import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class EventFindCondition {
    private String keyword;
    private LocalDate startDate;
    private LocalDate endDate;
    private EventStatus status;
}
