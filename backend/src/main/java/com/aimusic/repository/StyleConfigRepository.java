package com.aimusic.repository;

import com.aimusic.entity.StyleConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StyleConfigRepository extends JpaRepository<StyleConfig, Long> {
    
    Optional<StyleConfig> findByStyleName(String styleName);
    
    List<StyleConfig> findByIsActiveTrue();
    
}
