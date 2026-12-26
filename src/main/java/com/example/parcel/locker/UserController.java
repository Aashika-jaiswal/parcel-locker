package com.example.parcel.locker;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

    

    @RestController //handles web requests and replies with data
    @RequestMapping("/users") //base URL for all endpoints in this controller

    public class UserController {
        private final UserRepository repository;
        public UserController(UserRepository repository) {
            this.repository = repository;
        }
        @GetMapping
        public List<User> getAll(){
            return repository.findAll();

        }
        @PostMapping
    public User add(@RequestBody @Valid User user) {       
        user.setId(null);
        user.setRole(User.Role.resident);  // nobody can make themselves admin
        return repository.save(user);
    }
}

