package com.example.book.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.book.domain.BankInfo;

public interface BankInfoRepository extends JpaRepository<BankInfo, Long> {
}
