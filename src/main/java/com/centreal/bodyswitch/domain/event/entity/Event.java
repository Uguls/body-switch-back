package com.centreal.bodyswitch.domain.event.entity;

import com.centreal.bodyswitch.common.BaseTimeEntity;
import com.centreal.bodyswitch.domain.event.constant.EventStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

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

    @Column(nullable = false)
    private String author;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(name = "image_url")
    private List<String> imageUrl;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    public void increaseViewCount() {
        this.viewCount++;
    }

    public void checkExpired(LocalDate date) {
        if (date.isBefore(this.endDate)) {
            this.status = EventStatus.IN_PROGRESS;
        }
    }

}
