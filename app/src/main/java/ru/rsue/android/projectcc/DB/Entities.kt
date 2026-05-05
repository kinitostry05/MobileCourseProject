package ru.rsue.android.projectcc

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val password: String,
    val name: String? = null,
    val avatarPath: String? = null
)

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val fromCity: String,
    val toCity: String,
    val date: String,
    val time: String,
    val count: String
)
