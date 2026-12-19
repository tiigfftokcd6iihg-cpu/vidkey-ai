package com.example.data.local

import com.example.model.VideoAnalysis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(private val analysisDao: AnalysisDao) {
    val allAnalyses: Flow<List<VideoAnalysis>> =
        analysisDao.getAllAnalyses().map { entities -> entities.map { it.toDomain() } }

    suspend fun saveAnalysis(analysis: VideoAnalysis): Long {
        return analysisDao.insertAnalysis(AnalysisEntity.fromDomain(analysis))
    }

    suspend fun deleteById(id: Long) {
        analysisDao.deleteById(id)
    }
}
