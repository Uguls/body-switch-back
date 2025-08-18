package com.centreal.bodyswitch.domain.inquire.repository;

import com.centreal.bodyswitch.domain.inquire.entity.Inquire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InquireRepository extends JpaRepository<Inquire, Long>, InquireRepositoryCustom {
}
