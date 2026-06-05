package com.example.votingapp.data.local.dao

import androidx.room.*
import com.example.votingapp.data.local.entity.VoteOptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VoteOptionDao {

    @Query("SELECT * FROM vote_options ORDER BY votes DESC")
    fun getAllOptions(): Flow<List<VoteOptionEntity>>

    @Query("SELECT * FROM vote_options WHERE id = :id")
    fun getOptionById(id: Int): Flow<VoteOptionEntity?>

    @Query("SELECT * FROM vote_options WHERE id = :id")
    suspend fun getOptionByIdOnce(id: Int): VoteOptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOption(option: VoteOptionEntity)

    @Update
    suspend fun updateOption(option: VoteOptionEntity)

    @Query("DELETE FROM vote_options WHERE id = :id")
    suspend fun deleteById(id: Int)
}