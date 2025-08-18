package com.centreal.bodyswitch.domain.admin.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admin")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admin_id")
    private Long id;

    @Column(nullable = false, name = "login_id")
    private String loginId;

    @Column(nullable = false, name = "user_name")
    private String username;

    @Column(nullable = false)
    private String password;
}
