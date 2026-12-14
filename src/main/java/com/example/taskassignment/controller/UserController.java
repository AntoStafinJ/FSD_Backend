package com.example.taskassignment.controller;

import com.example.taskassignment.dto.common.ApiResponse;
import com.example.taskassignment.dto.common.PageResponseDto;
import com.example.taskassignment.dto.user.UpdateUserStatusDto;
import com.example.taskassignment.dto.user.UserResponseDto;
import com.example.taskassignment.mapper.DtoMapper;
import com.example.taskassignment.model.enums.Role;
import com.example.taskassignment.security.UserPrincipal;
import com.example.taskassignment.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "csrfToken")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Profile fetched", DtoMapper.user(principal.getUser())));
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<PageResponseDto<UserResponseDto>>> listUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        return ResponseEntity.ok(ApiResponse.success("Users fetched", userService.listUsers(role, pageable)));
    }

    @GetMapping("/members")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> listActiveMembers() {
        return ResponseEntity.ok(ApiResponse.success("Active members fetched", userService.listActiveMembers()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<UserResponseDto>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("User fetched", userService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserStatusDto dto) {
        return ResponseEntity.ok(ApiResponse.success("User status updated", userService.updateStatus(id, dto.active())));
    }
}
