package com.example.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.domain.Address;
import com.example.book.domain.User;
import com.example.book.repository.AddressRepository;
import com.example.book.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
    }

    @Transactional(readOnly = true)
    public List<Address> getAddresses(String username) {
        return addressRepository.findByUserOrderByIdDesc(getUser(username));
    }

    @Transactional(readOnly = true)
    public Address getAddress(String username, Long addressId) {
        return addressRepository.findByIdAndUser(addressId, getUser(username))
                .orElseThrow(() -> new EntityNotFoundException("Address not found: " + addressId));
    }

    @Transactional
    public Address saveAddress(String username, Address address) {
        User user = getUser(username);
        address.setUser(user);

        if (address.isDefaultAddress()) {
            clearDefaultAddresses(user);
        } else if (addressRepository.findByUserOrderByIdDesc(user).isEmpty()) {
            address.setDefaultAddress(true);
        }

        return addressRepository.save(address);
    }

    @Transactional
    public void setDefaultAddress(String username, Long addressId) {
        User user = getUser(username);
        Address address = addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new EntityNotFoundException("Address not found: " + addressId));

        clearDefaultAddresses(user);
        address.setDefaultAddress(true);
        addressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(String username, Long addressId) {
        User user = getUser(username);
        Address address = addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new EntityNotFoundException("Address not found: " + addressId));
        addressRepository.delete(address);

        if (address.isDefaultAddress()) {
            addressRepository.findByUserOrderByIdDesc(user).stream()
                    .findFirst()
                    .ifPresent(first -> {
                        first.setDefaultAddress(true);
                        addressRepository.save(first);
                    });
        }
    }

    private void clearDefaultAddresses(User user) {
        addressRepository.findByUserOrderByIdDesc(user).stream()
                .filter(Address::isDefaultAddress)
                .forEach(address -> {
                    address.setDefaultAddress(false);
                    addressRepository.save(address);
                });
    }
}