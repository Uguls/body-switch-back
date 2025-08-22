package com.centreal.bodyswitch.domain.admin.repository;

import com.centreal.bodyswitch.domain.admin.entity.Admin;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    @Cacheable(value = "admin", key = "#loginId")
    Optional<Admin> findByLoginId(String loginId);
}
