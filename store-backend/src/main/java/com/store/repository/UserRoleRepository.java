package com.store.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.model.entity.UserRole;
import com.store.model.entity.UserRoleId;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
}