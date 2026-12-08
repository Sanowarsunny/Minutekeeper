package com.example.minutekeeper.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate

/** A person who can log in. The password is NEVER stored as text - only as a BCrypt hash. */
@Entity
@Table(name = "app_users")
class AppUser(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, unique = true, length = 50)
    var username: String = "",

    @Column(nullable = false, unique = true, length = 150)
    var email: String = "",

    @Column(nullable = false, length = 100)
    var password: String = "",          // BCrypt hash (60 characters)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var role: Role = Role.MEMBER,

    @Column(nullable = false)
    var createdAt: LocalDate = LocalDate.now(),

    // Day 5: profile information (can be empty, so the type is String?)
    @Column(length = 100)
    var fullName: String? = null,

    @Column(length = 30)
    var phone: String? = null
)
