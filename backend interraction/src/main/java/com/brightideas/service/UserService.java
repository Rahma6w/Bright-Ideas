package com.brightideas.service;

import com.brightideas.dto.CurrentUserResponse;
import com.brightideas.dto.UserResponse;
import com.brightideas.exception.NotFoundException;
import com.brightideas.mapper.UserMapper;
import com.brightideas.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final int MAX_CONTRIBUTORS = 20;

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public CurrentUserResponse getCurrent(String userId) {
        return UserMapper.toCurrent(
                userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found.")));
    }

    public UserResponse getProfile(String userId) {
        return UserMapper.toResponse(
                userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found.")));
    }

    /** "People who lift us up": highest reputation first. */
    public List<UserResponse> topContributors(int limit) {
        int safeLimit = Math.min(Math.max(1, limit), MAX_CONTRIBUTORS);
        return userRepository.findAllByOrderByReputationDesc(PageRequest.of(0, safeLimit)).stream()
                .map(UserMapper::toResponse)
                .toList();
    }
}
