package com.centreal.bodyswitch.domain.notice.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateNoticeRequest {
    private String title;
    private String content;
}
