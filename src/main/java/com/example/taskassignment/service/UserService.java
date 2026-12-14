package com.example.taskassignment.service;

import com.example.taskassignment.dto.common.PageResponseDto;
import com.example.taskassignment.dto.user.UserResponseDto;
import com.example.taskassignment.exception.ResourceNotFoundException;
import com.example.taskassignment.mapper.DtoMapper;
import com.example.taskassignment.model.User;
import com.example.taskassignment.model.enums.Role;
import com.example.taskassignment.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDto getById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return DtoMapper.user(user);
    }

    public PageResponseDto<UserResponseDto> listUsers(Role role, Pageable pageable) {
        Page<User> page = (role != null)
                ? userRepository.findByRole(role, pageable)
                : userRepository.findAll(pageable);
        List<UserResponseDto> items = page.getContent().stream()
                .map(DtoMapper::user)
                .toList();
        return DtoMapper.page(page, items);
    }

    public List<UserResponseDto> listActiveMembers() {
        return userRepository.findByRoleAndActiveTrueOrderByNameAsc(Role.MEMBER)
                .stream()
                .map(DtoMapper::user)
                .toList();
    }

    public UserResponseDto updateStatus(String id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setActive(active);
        user.setUpdatedAt(Instant.now());
        return DtoMapper.user(userRepository.save(user));
    }
}
