package com.example.book.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.book.domain.RegistrationRequestEntity;

public interface RegistrationRequestRepository extends JpaRepository<RegistrationRequestEntity, Long> {
	Optional<RegistrationRequestEntity> findByUsername(String username);
	boolean existsByUsername(String username);

}
