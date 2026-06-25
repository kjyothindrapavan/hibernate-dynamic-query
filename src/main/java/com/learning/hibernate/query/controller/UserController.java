package com.learning.hibernate.query.controller;

import com.learning.hibernate.query.dao.UserDao;
import com.learning.hibernate.query.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserDao userDao;

    @PostMapping
    public String createUser(@RequestBody User user) {
        userDao.save(user);
        return "User created successfully";
    }

    @GetMapping
    public List<User> getUsers() {
        return userDao.list();
    }
}
