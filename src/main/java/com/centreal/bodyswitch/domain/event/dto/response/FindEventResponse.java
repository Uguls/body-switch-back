package com.centreal.bodyswitch.domain.event.dto.response;

import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FindEventResponse {
    private String title;
    private String content;
    private String subTitle;
    private String imgUrl;
    private LocalDate createdAt;
    private EventStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private EventNavigationResponse previousEvent;

    public FindEventResponse(String title, String content, String subTitle, String imgUrl, LocalDate createdAt, EventStatus status, LocalDate startDate, LocalDate endDate,  EventNavigationResponse previousEvent) {
        this.title = title;
        this.content = content;
        this.subTitle = subTitle;
        this.imgUrl = imgUrl;
        this.createdAt = createdAt;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.previousEvent = previousEvent;
    }
}
