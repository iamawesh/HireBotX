package com.hirebotx.repositories;

import com.hirebotx.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    Long countByRole(@Param("role") User.UserRole role);

    @Query("SELECT u FROM User u WHERE u.companyName = :companyName")
    java.util.List<User> findByCompanyName(@Param("companyName") String companyName);

    // ADD THIS MISSING METHOD:
    @Query("SELECT u.companyName, COUNT(u) FROM User u WHERE u.companyName IS NOT NULL GROUP BY u.companyName")
    List<Object[]> countUsersByCompany();
}