package com.whatsapp.repository;

import com.whatsapp.entity.OTP;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OTPRepository extends JpaRepository<OTP, Long> {
    Optional<OTP> findByDestinationAndCodeAndUsedFalse(String destination, String code);
    List<OTP> findByUserIdAndDestinationAndUsedFalse(Long userId, String destination);
    
    @Modifying
    @Query("UPDATE OTP o SET o.used = true WHERE o.id = :id")
    void markAsUsed(@Param("id") Long id);
    
    @Modifying
    @Query("DELETE FROM OTP o WHERE o.expiresAt < CURRENT_TIMESTAMP AND o.used = false")
    void deleteExpiredOtps();
}