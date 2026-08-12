package com.gamage.internship.service;

import com.gamage.internship.document.User;
import com.gamage.internship.model.Role;
import com.gamage.internship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public User createUser(User user) {
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setFullName(user.getFullName().trim());
        if (user.getInternId() != null) user.setInternId(user.getInternId().trim().toUpperCase());
        if (user.getRole() == Role.INTERN && (user.getInternId() == null || user.getInternId().isBlank())) {
            throw new IllegalArgumentException("Intern ID is required for intern accounts");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (user.getInternId() != null && userRepository.existsByInternId(user.getInternId())) {
            throw new RuntimeException("Intern ID already exists");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setActive(true);
        
        return userRepository.save(user);
    }
    
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> getInterns() {
        return userRepository.findByRole(Role.INTERN);
    }
    
    public List<User> getActiveInterns() {
        return userRepository.findByRoleAndActive(Role.INTERN, true);
    }
    
    public User updateUser(String id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (userDetails.getFullName() != null) user.setFullName(userDetails.getFullName());
        if (userDetails.getPhone() != null) user.setPhone(userDetails.getPhone());
        if (userDetails.getUniversity() != null) user.setUniversity(userDetails.getUniversity());
        if (userDetails.getInternId() != null) {
            String normalizedId = userDetails.getInternId().trim().toUpperCase();
            userRepository.findByInternId(normalizedId)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> { throw new IllegalArgumentException("Intern ID already exists"); });
            user.setInternId(normalizedId);
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    public User toggleUserActive(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setActive(!user.isActive());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }
}
