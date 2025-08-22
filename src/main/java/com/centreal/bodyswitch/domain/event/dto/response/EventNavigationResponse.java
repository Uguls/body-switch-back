package com.centreal.bodyswitch.domain.event.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventNavigationResponse {
    private Long id;
    private String title;
    private String subTitle;
    private String imgUrl;

    @QueryProjection
    public EventNavigationResponse(Long id, String title, String subTitle, String imgUrl) {
        this.id = id;
        this.title = title;
        this.subTitle = subTitle;
        this.imgUrl = imgUrl;
    }
}