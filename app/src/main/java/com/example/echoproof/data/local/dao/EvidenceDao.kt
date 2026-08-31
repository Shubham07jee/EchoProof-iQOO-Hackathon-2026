package com.example.echoproof.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.echoproof.data.local.entity.EvidenceCapsuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenceDao {
    @Query("SELECT * FROM evidence_capsules ORDER BY timestamp DESC")
    fun getAllEvidenceFlow(): Flow<List<EvidenceCapsuleEntity>>

    @Query("SELECT * FROM evidence_capsules ORDER BY timestamp DESC")
    suspend fun getAllEvidence(): List<EvidenceCapsuleEntity>

    @Query("SELECT * FROM evidence_capsules WHERE id = :id LIMIT 1")
    suspend fun getEvidenceById(id: String): EvidenceCapsuleEntity?

    @Query("SELECT * FROM evidence_capsules WHERE id = :id LIMIT 1")
    fun getEvidenceByIdFlow(id: String): Flow<EvidenceCapsuleEntity?>

    @Query("SELECT * FROM evidence_capsules ORDER BY timestamp DESC LIMIT 1")
    fun getLatestEvidenceFlow(): Flow<EvidenceCapsuleEntity?>

    @Query("SELECT * FROM evidence_capsules WHERE recordSha256Hash = :hash LIMIT 1")
    suspend fun getEvidenceByHash(hash: String): EvidenceCapsuleEntity?

    @Query("""
        SELECT * FROM evidence_capsules 
        WHERE eventNumber LIKE '%' || :query || '%' 
           OR recordSha256Hash LIKE '%' || :query || '%' 
           OR eventType LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
    """)
    fun searchEvidence(query: String): Flow<List<EvidenceCapsuleEntity>>

    @Query("SELECT COUNT(*) FROM evidence_capsules WHERE syncStatus != 'SYNCED'")
    fun getPendingSyncCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: EvidenceCapsuleEntity)

    @Update
    suspend fun updateEvidence(evidence: EvidenceCapsuleEntity)

    @Query("DELETE FROM evidence_capsules WHERE id = :id")
    suspend fun deleteEvidenceById(id: String)

    @Query("DELETE FROM evidence_capsules")
    suspend fun clearAllEvidence()
}
