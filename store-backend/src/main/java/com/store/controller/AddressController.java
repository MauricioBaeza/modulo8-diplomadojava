package com.store.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.store.model.dto.request.AddressRequestDto;
import com.store.model.dto.response.AddressResponseDto;
import com.store.service.impl.AddressService;

import jakarta.validation.Valid;

@RestController  
@RequestMapping("/api/addresses")
public class AddressController {
    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<AddressResponseDto>> findAllByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(addressService.findAllByUser(userId));
    }

    @GetMapping("/{addressId}/user/{userId}")
    public ResponseEntity<AddressResponseDto> findByAddressIdAndUserId(@PathVariable Long addressId, @PathVariable Long userId) {
        return ResponseEntity.ok(addressService.findByAddressIdAndUserId(addressId, userId));
    }

    @PutMapping("/{addressId}/user/{userId}")
    public ResponseEntity<AddressResponseDto> updateAddress(@PathVariable Long addressId,@PathVariable Long userId,@Valid @RequestBody AddressRequestDto address) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(addressService.updateAddress(addressId, userId, address));
    }

    @PostMapping("/{userId}")
    public ResponseEntity<AddressResponseDto> saveAddress(@PathVariable Long userId,@Valid @RequestBody AddressRequestDto address) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.saveAddress(address, userId));
    }

    @DeleteMapping("/{addressId}/user/{userId}")
    public ResponseEntity<AddressResponseDto> deleteAddress(@PathVariable Long addressId, @PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(addressService.deleteAddressById(addressId, userId));
    }

}