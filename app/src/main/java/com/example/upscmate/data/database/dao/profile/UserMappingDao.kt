package com.example.upscmate.data.database.dao.profile

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.upscmate.data.database.entity.profile.UserMapping

@Dao
interface UserMappingDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(userMapping: UserMapping): Long

    @Query("SELECT localUserId FROM user_mapping WHERE firebaseUserId = :firebaseUserId")
    suspend fun getLocalUserId(firebaseUserId: String): Long?

    @Query("SELECT firebaseUserId FROM user_mapping WHERE localUserId = :localUserId")
    suspend fun getFirebaseUserId(localUserId: Long): String?

    @Query("DELETE FROM user_mapping WHERE firebaseUserId = :firebaseUserId")
    suspend fun deleteByFirebaseUserId(firebaseUserId: String)
}
