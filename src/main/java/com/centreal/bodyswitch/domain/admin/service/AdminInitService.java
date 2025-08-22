package com.centreal.bodyswitch.domain.admin.service;

import com.centreal.bodyswitch.domain.admin.entity.Admin;
import com.centreal.bodyswitch.domain.admin.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminInitService implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (adminRepository.findByLoginId("admin").isEmpty()) {
            Admin admin = Admin.builder()
                    .loginId("admin")
                    .username("관리자")
                    .password(passwordEncoder.encode("admin123"))
                    .build();
            adminRepository.save(admin);
        }
    }
}