package com.ms.auth.repository;

import com.ms.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {


    RefreshToken findTopByUserIdOrderByCreatedAtDesc(Long userId);

}
