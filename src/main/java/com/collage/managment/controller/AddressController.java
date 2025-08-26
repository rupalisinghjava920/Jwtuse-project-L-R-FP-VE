package com.collage.managment.controller;

import com.collage.managment.entity.Address;
import com.collage.managment.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AddressController {

    @Autowired
    private AddressService addressService;

    @PostMapping("/address/{id}")
    public ResponseEntity<String> save(@PathVariable Integer id, @RequestBody Address address) {
        Address savedAddress = addressService.saveAddress(address, id);
        return ResponseEntity.ok("Address successfully saved with User ID: " + savedAddress.getUser().getId());
    }

//    @GetMapping("/user/{id}")
//    public ResponseEntity<List<Address>> getUserAddresses(@PathVariable Integer id) {
//        List<Address> addresses = addressService.getAddressesByUserId(id);
//        return ResponseEntity.ok(addresses);
//    }

    @GetMapping("/listAddress")
    public ResponseEntity<List<Address>> getAddresses() {
        List<Address> addresses = addressService.getAddresses();
        return ResponseEntity.ok(addresses);
    }

    // Update Address by Address ID
    @PutMapping("/updateAddress/{id}")
    public ResponseEntity<String> updateAddress(@PathVariable ("id") Integer id, @RequestBody Address newAddress) {
        addressService.updateAddress(id, newAddress);

        return ResponseEntity.ok("Address updated successfully");
    }


}
