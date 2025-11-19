package com.journalApp.controllers;

import com.journalApp.entity.User;
import com.journalApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserService userService;

    @PostMapping
    public ResponseEntity saveEntry(@RequestBody User user) {
        try {
            userService.saveEntry(user);
            return new ResponseEntity(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(user, HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping
    public ResponseEntity<User> getAllUsers() {
        List<User> users = userService.getAll();
        if (users.isEmpty() && users != null) {
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity(users, HttpStatus.OK);
    }

    @PutMapping
    public ResponseEntity getById(@RequestBody User user) {
        try {
            User foundUser = userService.findByUserName(user.getUserName());
            if (foundUser != null) {
                foundUser.setUserName(user.getUserName());
                foundUser.setPassword(user.getPassword());
            }
            userService.saveEntry(foundUser);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
