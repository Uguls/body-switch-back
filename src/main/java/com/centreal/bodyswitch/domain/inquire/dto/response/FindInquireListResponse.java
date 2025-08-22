package com.centreal.bodyswitch.domain.inquire.dto.response;

import com.centreal.bodyswitch.domain.inquire.constants.InquireStatus;
import com.centreal.bodyswitch.domain.inquire.entity.Inquire;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FindInquireListResponse {

    private List<InquireItem> events;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int size;
    private boolean hasNext;
    private boolean hasPrevious;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class InquireItem {
        private Long id;
        private LocalDate createdAt;
        private String name;
        private String content;
        private String phoneNumber;
        private String email;
        private InquireStatus status;

        public static InquireItem from(Inquire inquire) {
            return InquireItem.builder()
                    .id(inquire.getId())
                    .createdAt(inquire.getCreatedAt())
                    .content(inquire.getContent())
                    .name(inquire.getName())
                    .phoneNumber(inquire.getPhoneNumber())
                    .email(inquire.getEmail())
                    .status(inquire.getStatus())
                    .build();
        }
    }

    public static FindInquireListResponse from(Page<Inquire> page) {
        List<InquireItem> inquireItems = page.getContent().stream()
                .map(InquireItem::from)
                .toList();

        return FindInquireListResponse.builder()
                .events(inquireItems)
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .size(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

}
