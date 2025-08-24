package com.ms.auth.repository;

import com.ms.auth.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {

    Otp findTopByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);

    List<Otp> findAllByUserIdAndStatus(Long id, String name);
}
