package com.centreal.bodyswitch.domain.inquire.dto.response;

import com.centreal.bodyswitch.domain.event.dto.response.EventNavigationResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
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
    private String imgUrl;
    private LocalDate endDate;
    private LocalDate createdAt;
    private EventNavigationResponse previousEvent;

    @QueryProjection
    public FindEventResponse(String title, String content, String imgUrl, LocalDate endDate, LocalDate createdAt) {
        this.title = title;
        this.content = content;
        this.imgUrl = imgUrl;
        this.endDate = endDate;
        this.createdAt = createdAt;
    }

    public FindEventResponse(String title, String content, String imgUrl, LocalDate endDate, LocalDate createdAt, EventNavigationResponse previousEvent) {
        this.title = title;
        this.content = content;
        this.imgUrl = imgUrl;
        this.endDate = endDate;
        this.createdAt = createdAt;
        this.previousEvent = previousEvent;
    }
}
