package com.example.core_system_rbac.repositories;

import com.example.core_system_rbac.entities.Permission;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface IPermissionRepository extends IMasterDataRepository<Permission, UUID> {

    List<Permission> findByGroupAndIsDeletedFalse(String group);

    Optional<Permission> findByNameAndIsDeletedFalse(String name);

    @Query("SELECT p.code FROM Permission p WHERE p.isDeleted = false")
    Set<String> findAllPermissionsCode();

    @Query("""
        SELECT DISTINCT p.code
        FROM Permission p
        JOIN RolePermission rp ON rp.permission.id = p.id
        JOIN Role r ON r.id = rp.role.id
        JOIN UserRole ur ON ur.role.id = r.id
        WHERE ur.user.id = :userId
          AND r.isDeleted = false
          AND p.isDeleted = false
    """)
    Set<String> findPermissionCodesByUserId(@Param("userId") UUID userId);
}