package com.centreal.bodyswitch.common.security;

import com.centreal.bodyswitch.domain.admin.entity.Admin;
import com.centreal.bodyswitch.domain.admin.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@EnableMethodSecurity
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

	private final AdminRepository adminRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByLoginId((username)).orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다: "));

		return new CustomUserDetails(admin);
	}
}
