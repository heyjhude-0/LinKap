package com.group13.linkap.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.group13.linkap.data.local.entity.Resident
import kotlinx.coroutines.flow.Flow

@Dao
interface ResidentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResident(resident: Resident)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResidents(residents: List<Resident>)

    @Update
    suspend fun updateResident(resident: Resident)

    @Delete
    suspend fun deleteResident(resident: Resident)

    @Query("SELECT * FROM residents WHERE barangayId = :barangayId AND isActive = 1 ORDER BY lastName ASC")
    fun getAllResidents(barangayId: String): Flow<List<Resident>>

    @Query("SELECT * FROM residents WHERE barangayId = :barangayId AND isActive = 0 ORDER BY lastName ASC")
    fun getArchivedResidents(barangayId: String): Flow<List<Resident>>

    @Query("SELECT * FROM residents WHERE householdId = :householdId AND barangayId = :barangayId AND isActive = 1 ORDER BY lastName ASC")
    fun getResidentsByHousehold(householdId: String, barangayId: String): Flow<List<Resident>>

    @Query("SELECT * FROM residents WHERE residentId = :residentId AND barangayId = :barangayId")
    suspend fun getResidentById(residentId: String, barangayId: String): Resident?

    @Query("SELECT * FROM residents WHERE residentId = :residentId LIMIT 1")
    suspend fun getResidentByIdAnyBarangay(residentId: String): Resident?

    @Query("SELECT * FROM residents WHERE syncStatus IN ('PENDING', 'FAILED') AND barangayId = :barangayId")
    suspend fun getPendingResidents(barangayId: String): List<Resident>

    @Query("UPDATE residents SET syncStatus = :status, lastSyncedAt = :lastSyncedAt WHERE residentId = :residentId")
    suspend fun updateSyncStatus(residentId: String, status: String, lastSyncedAt: Long? = System.currentTimeMillis())

    @Query("UPDATE residents SET isActive = :isActive, syncStatus = 'PENDING', updatedAt = :updatedAt WHERE residentId = :residentId")
    suspend fun updateArchiveStatus(residentId: String, isActive: Boolean, updatedAt: Long = System.currentTimeMillis())
}
