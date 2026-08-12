package com.gamage.internship.repository;

import com.gamage.internship.document.User;
import com.gamage.internship.model.Role;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByInternId(String internId);
    List<User> findByRole(Role role);
    List<User> findByRoleAndActive(Role role, boolean active);
    boolean existsByEmail(String email);
    boolean existsByInternId(String internId);
}
