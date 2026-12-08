package com.store.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.store.exception.AccountErrorException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.dto.request.AddressRequestDto;
import com.store.model.dto.response.AddressResponseDto;
import com.store.model.entity.Address;
import com.store.model.entity.User;
import com.store.repository.AddressRepository;
import com.store.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service 
@AllArgsConstructor 
public class AddressService {
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public List<AddressResponseDto> findAllByUser(Long userAuthenticated) {
        /* return addresses.stream().map(a -> {
            return convertEntityToDto(a);
        }).collect(Collectors.toList());
        */
       User user = userRepository.findById(userAuthenticated).orElseThrow(() -> new AccountErrorException("No se encontro el usuario: " + userAuthenticated));
        return addressRepository.findAllByUser_UserId(user.getUserId()).stream().map(this::convertEntityToDto).toList();
    }

    public AddressResponseDto findByAddressIdAndUserId(Long addressId, Long userAuthenticated) {
        User user = userRepository.findById(userAuthenticated).orElseThrow(() -> new AccountErrorException("No se encontro el usuario: " + userAuthenticated));
        Address address = addressRepository.findByAddressIdAndUser_UserId(addressId, user.getUserId()).orElseThrow(() -> new ResourceNotFoundException("Direccion no encontrada"));
        return convertEntityToDto(address);
    }

    public AddressResponseDto updateAddress(Long addressId, Long userId, AddressRequestDto address) {
        if (!addressRepository.existsByAddressIdAndUserUserId(addressId, userId)) {
            throw new ResourceNotFoundException("No se encontro vinculada la direccion " + addressId + " con el usuario. " + userId);
        }
        Address address2 = addressRepository.findByAddressIdAndUser_UserId(addressId, userId).orElseThrow(() -> new ResourceNotFoundException("No se encontro la direccion " + addressId + " relacionada al usuario " + userId));
        address2.setAlias(address.getAlias());
        address2.setRecipientName(address.getRecipientName());
        address2.setPhone(address.getPhone());
        address2.setStreet(address.getStreet());
        address2.setExtNumber(address.getExtNumber());
        address2.setIntNumber(address.getIntNumber());
        address2.setNeighborhood(address.getNeighborhood());
        address2.setCity(address.getCity());
        address2.setState(address.getState());
        address2.setZipCode(address.getZipCode());
        address2 = addressRepository.save(address2);
        return convertEntityToDto(address2);
    }

    public AddressResponseDto saveAddress(AddressRequestDto dto, Long userAuthenticated) {
        User user = userRepository.findById(userAuthenticated).orElseThrow(() -> new AccountErrorException("No se encontro el usuario: " + userAuthenticated));
        Address address = convertDtoEntity(dto, user);
        address = addressRepository.save(address);
        return convertEntityToDto(address);
    }
    
    public AddressResponseDto deleteAddressById(Long addressId, Long userAuthenticated) {
        if (!addressRepository.existsByAddressIdAndUserUserId(addressId, userAuthenticated)) {
            throw new ResourceNotFoundException("No se encontro vinculada la direccion " + addressId + " con el usuario. " + userAuthenticated);
        }
        Address address = addressRepository.findById(addressId).orElseThrow(() -> new ResourceNotFoundException("No se encontro la direccion " + addressId));
        addressRepository.deleteById(addressId);
        return convertEntityToDto(address);
    }

    private AddressResponseDto convertEntityToDto(Address address) {
        return new AddressResponseDto(address.getAddressId(), address.getUser().getUserId(), address.getAlias(), address.getRecipientName(),
            address.getPhone(), address.getStreet(), address.getExtNumber(), address.getIntNumber(), address.getNeighborhood(),
            address.getCity(), address.getState(), address.getZipCode(), address.getCountry());
    }

    private Address convertDtoEntity(AddressRequestDto dto, User user) {
        Address address = new Address();
        address.setUser(user);
        address.setAlias(dto.getAlias());
        address.setRecipientName(dto.getRecipientName());
        address.setPhone(dto.getPhone());
        address.setStreet(dto.getStreet());
        address.setExtNumber(dto.getExtNumber());
        address.setIntNumber(dto.getIntNumber());
        address.setNeighborhood(dto.getNeighborhood());
        address.setCity(dto.getCity());
        address.setState(dto.getState());
        address.setZipCode(dto.getZipCode());
        address.setCountry(dto.getCountry() == null || dto.getCountry().isBlank()? "Mexico": dto.getCountry().trim());
        return address;
    }

}
