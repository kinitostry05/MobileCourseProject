package ru.rsue.android.projectcc.DB

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ru.rsue.android.projectcc.Ticket
import ru.rsue.android.projectcc.User

@Database(entities = [User::class, Ticket::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao // Теперь ссылается напрямую на интерфейс

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "travel_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
