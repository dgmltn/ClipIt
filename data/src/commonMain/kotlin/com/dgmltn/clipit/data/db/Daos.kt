package com.dgmltn.clipit.data.db

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipDao {
    @Query("SELECT * FROM clips ORDER BY sortIndex") fun observeAll(): Flow<List<ClipEntity>>

    @Query("SELECT * FROM clips ORDER BY sortIndex") suspend fun all(): List<ClipEntity>

    @Query("SELECT * FROM clips WHERE id = :id") suspend fun byId(id: String): ClipEntity?

    @Query("SELECT COUNT(*) FROM clips WHERE audioFile = :audioFile")
    suspend fun countUsing(audioFile: String): Int

    @Upsert suspend fun upsert(clip: ClipEntity)

    @Query("DELETE FROM clips WHERE id = :id") suspend fun delete(id: String)

    @Query("UPDATE clips SET sortIndex = :sortIndex WHERE id = :id")
    suspend fun setSortIndex(
        id: String,
        sortIndex: Int,
    )

    @Transaction
    suspend fun setOrder(ids: List<String>) {
        ids.forEachIndexed { index, id -> setSortIndex(id, index) }
    }
}

@Dao
interface DraftDao {
    @Query("SELECT * FROM drafts ORDER BY createdAt DESC") fun observeAll(): Flow<List<DraftEntity>>

    @Query("SELECT * FROM drafts WHERE id = :id") suspend fun byId(id: String): DraftEntity?

    @Upsert suspend fun upsert(draft: DraftEntity)

    @Query("DELETE FROM drafts WHERE id = :id") suspend fun delete(id: String)
}
