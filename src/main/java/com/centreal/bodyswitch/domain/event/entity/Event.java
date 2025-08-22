package com.centreal.bodyswitch.domain.event.entity;

import com.centreal.bodyswitch.common.BaseTimeEntity;
import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "event")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Event extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, name = "sub_title")
    private String subTitle;

    @Column(nullable = false)
    private String author;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(name = "image_url")
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    public void increaseViewCount() {
        this.viewCount++;
    }

    public void checkStatus(LocalDate startDate, LocalDate endDate) {
        LocalDate now = LocalDate.now();
        if (now.isBefore(startDate)) {
            this.status = EventStatus.UPCOMING;
        } else if (now.isAfter(endDate)) {
            this.status = EventStatus.EXPIRED;
        } else {
            this.status = EventStatus.IN_PROGRESS;
        }
    }

    public void updateImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void updateEvent(String title, String subTitle, String content, LocalDate startDate, LocalDate endDate) {
        this.title = title;
        this.subTitle = subTitle;
        this.content = content;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void updateStatus(EventStatus status) {
        this.status = status;
    }

    @Builder
    public Event(String title, String subTitle, String author, String content, LocalDate startDate, LocalDate endDate) {
        this.title = title;
        this.subTitle = subTitle;
        this.author = author;
        this.content = content;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
