package com.dibimbing.ticketing_api.repository;

import com.dibimbing.ticketing_api.entity.Role;
import com.dibimbing.ticketing_api.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
