package com.example.gk.data.model

data class User(
    var id: String = "",
    var email: String = "",
    var name: String = "",
    var role: String = "user" // user | admin
)
