package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.entity.AppUser;
import com.mil.dashboard.execdashboard.exception.ErrorCode;
import com.mil.dashboard.execdashboard.exception.ResourceNotFoundException;
import com.mil.dashboard.execdashboard.repository.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class AppUserService {

    private final UserRepository userRepository;

    public AppUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found",
                        ErrorCode.ERR_GENERIC.name()));
    }
}
