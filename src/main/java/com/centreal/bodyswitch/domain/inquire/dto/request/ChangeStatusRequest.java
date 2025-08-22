package com.centreal.bodyswitch.domain.inquire.dto.request;

import com.centreal.bodyswitch.domain.inquire.constants.InquireStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ChangeStatusRequest {
    private InquireStatus status;
}
