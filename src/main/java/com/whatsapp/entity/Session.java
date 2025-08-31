package com.whatsapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Session {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	private String deviceId;

	private String deviceType;

	private String ipAddress;

	private String userAgent;

	private String authToken;

	@CreationTimestamp
	private LocalDateTime createdAt;

	private LocalDateTime expiresAt;

	private LocalDateTime lastActivityAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		lastActivityAt = LocalDateTime.now();
		expiresAt = LocalDateTime.now().plusMinutes(20);
	}
}