package ru.rsue.android.projectcc.DB

import androidx.room.*
import ru.rsue.android.projectcc.Ticket
import ru.rsue.android.projectcc.User

@Dao
interface AppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registerUser(user: User)
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUser(email: String): User?
    @Query("UPDATE users SET name = :newName WHERE email = :email")
    suspend fun updateUserName(email: String, newName: String?)
    @Query("UPDATE users SET password = :newPassword WHERE email = :email")
    suspend fun updatePassword(email: String, newPassword: String)
    @Query("UPDATE users SET avatarPath = :path WHERE email = :email")
    suspend fun updateAvatarPath(email: String, path: String?)
    @Insert
    suspend fun addTicket(ticket: Ticket)
    @Query("SELECT * FROM tickets WHERE userEmail = :email")
    suspend fun getUserTickets(email: String): List<Ticket>
    @Delete
    suspend fun deleteTicket(ticket: Ticket)
}
