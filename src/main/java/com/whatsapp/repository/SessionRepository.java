package com.whatsapp.repository;

import com.whatsapp.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findByAuthToken(String authToken);
    List<Session> findByUserIdAndDeviceIdAndExpiresAtAfter(Long userId, String deviceId, LocalDateTime expiresAt);
    
    @Modifying
    @Query("UPDATE Session s SET s.expiresAt = :expiresAt WHERE s.authToken = :authToken")
    void updateExpiresAt(@Param("authToken") String authToken, @Param("expiresAt") LocalDateTime expiresAt);
    
    @Modifying
    @Query("DELETE FROM Session s WHERE s.expiresAt < :now")
    void deleteExpiredSessions(@Param("now") LocalDateTime now);
}