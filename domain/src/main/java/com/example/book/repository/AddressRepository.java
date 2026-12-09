package com.example.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.book.domain.Address;
import com.example.book.domain.User;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUser(User user);
    List<Address> findByUserOrderByIdDesc(User user);
    Optional<Address> findByIdAndUser(Long id, User user);
    Optional<Address> findFirstByUserAndDefaultAddressTrue(User user);
}
