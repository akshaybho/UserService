package com.hotel.UserService.services;

import com.hotel.UserService.entities.User;

import java.util.List;

public interface UserService {

    //create
    User saveUser(User user);

    //gte all users
    List<User> getAllUser();

    //get single user of given userId
    User getUser(String userId);


    //Assignment
    //make on delete and update
}
