package com.example.votingapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.votingapp.data.local.dao.VoteOptionDao
import com.example.votingapp.data.local.entity.VoteOptionEntity

@Database(entities = [VoteOptionEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun voteOptionDao(): VoteOptionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "voting_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}