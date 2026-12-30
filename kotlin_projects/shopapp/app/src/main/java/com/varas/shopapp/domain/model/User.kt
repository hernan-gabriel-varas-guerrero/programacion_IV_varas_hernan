package com.varas.shopapp.domain.model

data class User(
    val id:         Int,
    val username:   String,
    val email:      String,
    val firstName:  String,
    val lastName:   String,
    val isStaff:    Boolean,
    val isActive:   Boolean,
    val dateJoined: String? = null,
    val numOrders:  Int,
    val avatarUrl:  String? = null,    // URL absoluta del avatar (null si no tiene)
)

data class UserPayload(
    val username:  String,
    val email:     String,
    val firstName: String,
    val lastName:  String,
    val isStaff:   Boolean,
    val isActive:  Boolean,
    val password:  String? = null,
)
