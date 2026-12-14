package com.example.taskassignment.repository;

import com.example.taskassignment.model.User;
import com.example.taskassignment.model.enums.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByRoleAndActiveTrueOrderByNameAsc(Role role);

    Page<User> findByRole(Role role, Pageable pageable);
}
