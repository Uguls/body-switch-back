package com.centreal.bodyswitch.domain.notice.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FindNoticeResponse {
    private String title;
    private String content;
    private LocalDate createdAt;

    @QueryProjection
    public FindNoticeResponse(String title, String content, LocalDate createdAt) {
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
    }
}
