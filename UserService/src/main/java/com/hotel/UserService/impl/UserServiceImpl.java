package com.hotel.UserService.impl;

import com.hotel.UserService.entities.Hotel;
import com.hotel.UserService.entities.Rating;
import com.hotel.UserService.entities.User;
import com.hotel.UserService.repositories.UserRepository;
import com.hotel.UserService.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.lang.module.ResolutionException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestTemplate restTemplate;

    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public User saveUser(User user) {

        //generate unique user id
        String randomUserId = UUID.randomUUID().toString();
        user.setUserId(randomUserId);
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUser() {

        return userRepository.findAll();
    }

    @Override
    public User getUser(String userId) {

        //get user from database with the help of user repository
        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResolutionException("User with given id is not found on the server!! :"+userId));
        //fetch rating of the above
        Rating []ratingsOfUser = restTemplate.getForObject("http://RATINGSERVICE/ratings/users/"+user.getUserId(), Rating[].class);
        logger.info(" {} ",ratingsOfUser);

        List <Rating> ratings = Arrays.stream(ratingsOfUser).toList();
        List <Rating> ratingList = ratings.stream().map(rating->{
//http://localhost:8082/hotels/9d5bf779-9783-476f-b161-864b193d03d0
            ResponseEntity<Hotel> forEntity = restTemplate.getForEntity("http://HPTELSERVICE/hotels/"+rating.getHotelId(), Hotel.class);
            Hotel hotel = forEntity.getBody();

            logger.info("response status code :{}", forEntity.getStatusCode());

            rating.setHotel(hotel);

            return rating;
        }).collect(Collectors.toList());
        user.setRatings(ratingList);
        return user;
    }
}
