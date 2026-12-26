package com.example.parcel.locker;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
@RestController //handles web requests and replies with data
@RequestMapping("/lockers") //base URL for all endpoints in this controller


public class LockerController {
    private final LockerRepository repository;
    public LockerController(LockerRepository repository) {
        this.repository = repository;
    }
    @GetMapping
    public List<Locker> getAll(){
        return repository.findAll();

    }
    @PostMapping
    public Locker add(@RequestBody @Valid Locker locker){
        locker.setId(null);
        locker.setStatus(Locker.Status.available);
        return repository.save(locker);
    }
}
