package org.example.model

data class User(
    val id: Int,
    val name: String,
    val email: String
)

data class UserCreate(
    val name: String,
    val email: String
)

data class UserUpdate(
    val name: String,
    val email: String
)
