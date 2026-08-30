package com.aquatrack.user.repository;

import com.aquatrack.common.enums.UserRole;
import com.aquatrack.user.entity.User;
import com.aquatrack.auth.dto.response.UserAuthResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>,
        JpaSpecificationExecutor<User> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);

    @Query("""
        SELECT new com.aquatrack.auth.dto.response.UserAuthResponse
        (u.id, u.username, u.role ,u.accountStatus)
        FROM User u WHERE u.id = :id
        """)
    Optional<UserAuthResponse> getAuthUserById(Long id);

    long countByRole(UserRole role);

}