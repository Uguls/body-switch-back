package com.centreal.bodyswitch.domain.notice.dto.response;

import com.centreal.bodyswitch.domain.notice.entity.Notice;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FindNoticeListResponse {

    private List<NoticeItem> notices;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int size;
    private boolean hasNext;
    private boolean hasPrevious;

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NoticeItem {
        private Long id;
        private String title;
        private String content;
        private String author;
        private LocalDate createdAt;
        private Integer viewCount;

        public static NoticeItem from(Notice notice) {
            return NoticeItem.builder()
                    .id(notice.getId())
                    .title(notice.getTitle())
                    .content(notice.getContent())
                    .author(notice.getAuthor())
                    .createdAt(notice.getCreatedAt())
                    .viewCount(notice.getViewCount())
                    .build();
        }
    }

    public static FindNoticeListResponse from(Page<Notice> page) {
        List<NoticeItem> noticeItems = page.getContent().stream()
                .map(NoticeItem::from)
                .toList();

        return FindNoticeListResponse.builder()
                .notices(noticeItems)
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .size(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}