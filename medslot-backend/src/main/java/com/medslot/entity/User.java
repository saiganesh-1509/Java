package com.medslot.entity;

import com.medslot.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class User 
{

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false, length = 120)
	    private String fullName;

	    @Column(nullable = false, unique = true, length = 150)
	    private String email;

	    @Column(nullable = false)
	    private String passwordHash;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false, length = 20)
	    private Role role;

	    @CreationTimestamp
	    @Column(nullable = false, updatable = false)
	    private Instant createdAt;
	}


