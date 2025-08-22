package com.centreal.bodyswitch.domain.notice.entity;

import com.centreal.bodyswitch.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "notice")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notice extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    public void increaseViewCount() {
        this.viewCount++;
    }

    public void updateNotice(String title, String content) {
        this.title = title;
        this.content = content;
    }

    @Builder
    public Notice(String title, String author, String content) {
        this.title = title;
        this.author = author;
        this.content = content;
    }
}
