package com.library.repository;

import com.library.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for SystemConfig entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long> {

    Optional<SystemConfig> findByConfigKey(String configKey);

    boolean existsByConfigKey(String configKey);

    List<SystemConfig> findByCategory(String category);

    @Query("SELECT c FROM SystemConfig c WHERE c.isActive = true ORDER BY c.category, c.displayOrder")
    List<SystemConfig> findAllActive();

    @Query("SELECT c FROM SystemConfig c WHERE c.isEditable = true ORDER BY c.category, c.displayOrder")
    List<SystemConfig> findAllEditable();

    @Query("SELECT c FROM SystemConfig c WHERE c.category = :category AND c.isActive = true ORDER BY c.displayOrder")
    List<SystemConfig> findByCategoryActive(@Param("category") String category);

    @Query("SELECT DISTINCT c.category FROM SystemConfig c WHERE c.isActive = true ORDER BY c.category")
    List<String> findAllCategories();

    @Query("SELECT c.configValue FROM SystemConfig c WHERE c.configKey = :key")
    String getValueByKey(@Param("key") String key);
}
