package com.library.repository;

import com.library.entity.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository interface for Permission entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findByName(String name);

    boolean existsByName(String name);

    Page<Permission> findByIsActiveTrue(Pageable pageable);

    List<Permission> findByIsActiveTrue();

    List<Permission> findByResource(String resource);

    List<Permission> findByCategory(String category);

    List<Permission> findByAction(Permission.PermissionAction action);

    @Query("SELECT p FROM Permission p WHERE p.resource = :resource AND p.action = :action")
    Optional<Permission> findByResourceAndAction(@Param("resource") String resource, 
                                                  @Param("action") Permission.PermissionAction action);

    @Query("SELECT p FROM Permission p WHERE p.name IN :names AND p.isActive = true")
    Set<Permission> findByNameIn(@Param("names") Set<String> names);

    @Query("SELECT p FROM Permission p WHERE p.isSystem = true")
    List<Permission> findSystemPermissions();

    @Query("SELECT DISTINCT p.resource FROM Permission p WHERE p.isActive = true ORDER BY p.resource")
    List<String> findAllResources();

    @Query("SELECT DISTINCT p.category FROM Permission p WHERE p.category IS NOT NULL AND p.isActive = true ORDER BY p.category")
    List<String> findAllCategories();

    @Query("SELECT p FROM Permission p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.displayName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Permission> searchPermissions(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    Set<Permission> findByRoleId(@Param("roleId") Long roleId);

    @Query("SELECT COUNT(r) FROM Role r JOIN r.permissions p WHERE p.id = :permissionId")
    long countRolesWithPermission(@Param("permissionId") Long permissionId);

    List<Permission> findByIdIn(List<Long> ids);
}
