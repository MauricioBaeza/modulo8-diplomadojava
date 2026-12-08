package com.store.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.store.model.entity.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findAllByUser_UserId(Long userId);
    Optional<Address> findByAddressIdAndUser_UserId(Long addresId, Long userId);
    boolean existsByAddressIdAndUserUserId(Long addressId, Long userId);
}