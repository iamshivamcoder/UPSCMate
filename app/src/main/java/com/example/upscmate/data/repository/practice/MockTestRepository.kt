package com.example.upscmate.data.repository.practice

import com.example.upscmate.data.database.dao.practice.MockTestDao
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject

interface MockTestRepository {
    fun getAllMockTests(): Flow<List<MockTestEntity>>
    suspend fun getMockTestById(id: Long): MockTestEntity?
    fun getPendingMockTests(): Flow<List<MockTestEntity>>
    fun getCompletedMockTests(): Flow<List<MockTestEntity>>
    fun getMockTestsByDateRange(startDate: Date, endDate: Date): Flow<List<MockTestEntity>>
    suspend fun insertMockTest(mockTest: MockTestEntity): Long
    suspend fun updateMockTest(mockTest: MockTestEntity)
    suspend fun deleteMockTest(mockTest: MockTestEntity)
    suspend fun deleteMockTestById(id: Long)
}

class MockTestRepositoryImpl @Inject constructor(
    private val mockTestDao: MockTestDao
) : MockTestRepository {
    
    override fun getAllMockTests(): Flow<List<MockTestEntity>> =
        mockTestDao.getAllMockTests()

    override suspend fun getMockTestById(id: Long): MockTestEntity? =
        mockTestDao.getMockTestById(id)

    override fun getPendingMockTests(): Flow<List<MockTestEntity>> =
        mockTestDao.getPendingMockTests()

    override fun getCompletedMockTests(): Flow<List<MockTestEntity>> =
        mockTestDao.getCompletedMockTests()

    override fun getMockTestsByDateRange(startDate: Date, endDate: Date): Flow<List<MockTestEntity>> =
        mockTestDao.getMockTestsByDateRange(startDate, endDate)

    override suspend fun insertMockTest(mockTest: MockTestEntity): Long =
        mockTestDao.insertMockTest(mockTest)

    override suspend fun updateMockTest(mockTest: MockTestEntity) =
        mockTestDao.updateMockTest(mockTest)

    override suspend fun deleteMockTest(mockTest: MockTestEntity) =
        mockTestDao.deleteMockTest(mockTest)

    override suspend fun deleteMockTestById(id: Long) =
        mockTestDao.deleteMockTestById(id)
}