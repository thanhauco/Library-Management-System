package com.library.repository;

import com.library.entity.Role;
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
 * Repository interface for Role entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);

    Page<Role> findByIsActiveTrue(Pageable pageable);

    List<Role> findByIsActiveTrue();

    @Query("SELECT r FROM Role r WHERE r.isDefault = true AND r.isActive = true")
    Optional<Role> findDefaultRole();

    @Query("SELECT r FROM Role r WHERE r.isDefault = true AND r.isActive = true")
    List<Role> findDefaultRoles();

    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions WHERE r.name = :name")
    Optional<Role> findByNameWithPermissions(@Param("name") String name);

    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions WHERE r.id = :id")
    Optional<Role> findByIdWithPermissions(@Param("id") Long id);

    @Query("SELECT r FROM Role r WHERE r.name IN :names AND r.isActive = true")
    Set<Role> findByNameIn(@Param("names") Set<String> names);

    @Query("SELECT r FROM Role r ORDER BY r.hierarchyLevel ASC")
    List<Role> findAllOrderByHierarchy();

    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.id = :roleId")
    long countUsersWithRole(@Param("roleId") Long roleId);

    @Query("SELECT r FROM Role r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(r.displayName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Role> searchRoles(@Param("keyword") String keyword, Pageable pageable);

    List<Role> findByIdIn(List<Long> ids);
}
