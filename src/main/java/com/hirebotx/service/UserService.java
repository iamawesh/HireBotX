package com.hirebotx.service;

import com.hirebotx.entities.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {
    User registerUser(User user);
    User findByEmail(String email);
    User findById(Long id);
    User updateUser(Long userId, User userDetails);
    void deleteUser(Long userId);
    Long getTotalUsersCount();
    Long getUsersCountByRole(User.UserRole role);
    // NEW: User analytics by company/country
    List<Object[]> getUserStatsByCompany();
}