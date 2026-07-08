package com.aimusic.repository;

import com.aimusic.entity.MusicComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MusicCompositionRepository extends JpaRepository<MusicComposition, Long> {
    
    List<MusicComposition> findByStyle(String style);
    
    List<MusicComposition> findByNameContaining(String name);
    
    List<MusicComposition> findByOrderByCreatedAtDesc();
    
}
