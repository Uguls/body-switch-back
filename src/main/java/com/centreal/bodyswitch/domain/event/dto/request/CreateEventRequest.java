package com.centreal.bodyswitch.domain.event.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class CreateEventRequest {
    private String title;
    private String subTitle;
    private String content;
    private LocalDate startDate;
    private LocalDate endDate;
}
