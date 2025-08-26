package com.collage.managment.service;

import com.collage.managment.entity.Address;
import com.collage.managment.entity.User;
import com.collage.managment.repo.AddressRepository;
import com.collage.managment.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;
    public Address saveAddress(Address address,Integer id){

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        address.setUser(user);
        return addressRepository.save(address);
    }


    //fetch user id by address
//    public List<Address> getAddressesByUserId(Integer id) {
//        return addressRepository.findByUserId(id);
//    }

    //fetch only address
    public List<Address> getAddresses() {
        return addressRepository.findAll();
    }


    //update address
    @Transactional
    public Address updateAddress(Integer id, Address newAddress) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        address.setHouseNumber(newAddress.getHouseNumber());
        address.setCity(newAddress.getCity());
        address.setState(newAddress.getState());
        address.setPinCode(newAddress.getPinCode());
        address.setCountry(newAddress.getCountry());

        System.out.println("Old Address: " + address);
        System.out.println("New Address: " + newAddress);

        return addressRepository.save(address);

//        newAddress.setPinCode(newAddress.getPinCode());
//        newAddress.setHouseNumber(newAddress.getHouseNumber());
//        newAddress.setCity(newAddress.getCity());
//        newAddress.setCountry(newAddress.getCountry());
//        newAddress.setState(newAddress.getState());
    }
}
