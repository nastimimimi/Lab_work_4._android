package com.example.votingapp.data.repository

import com.example.votingapp.data.local.dao.VoteOptionDao
import com.example.votingapp.data.local.entity.VoteOptionEntity

class VoteOptionRepository(private val dao: VoteOptionDao) {

    val allOptions = dao.getAllOptions()

    fun getOptionById(id: Int) = dao.getOptionById(id)

    suspend fun addOption(option: VoteOptionEntity) {
        dao.insertOption(option)
    }

    suspend fun vote(id: Int) {
        val current = dao.getOptionByIdOnce(id) ?: return
        dao.updateOption(current.copy(votes = current.votes + 1))
    }

    suspend fun deleteOption(id: Int) {
        dao.deleteById(id)
    }
}