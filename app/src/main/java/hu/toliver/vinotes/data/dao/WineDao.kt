package hu.toliver.vinotes.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import hu.toliver.vinotes.data.local.entity.WineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WineDao {
    @Query("SELECT * FROM wines ORDER BY name ASC")
    fun getAll(): Flow<List<WineEntity>>

    @Query("SELECT * FROM wines WHERE id = :id")
    suspend fun getById(id: String): WineEntity?

    @Query("""
        SELECT * FROM wines 
        WHERE (:region IS NULL OR region = :region)
        AND (:colour IS NULL OR colour = :colour)
        AND (:yearFrom IS NULL OR year >= :yearFrom)
        AND (:yearTo IS NULL OR year <= :yearTo)
        ORDER BY name ASC
    """)
    fun getFiltered(
        region: String? = null,
        colour: String? = null,
        yearFrom: Int? = null,
        yearTo: Int? = null
    ): Flow<List<WineEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNotExists(wine: WineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(wine: WineEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(wines: List<WineEntity>)

    /**
     * One-off repair for wines stored as RED under 1.0.x colour parsing but rosé in the catalogue.
     * Updates only the colour column when the row is still the old RED fallback.
     */
    @Query("""
        UPDATE wines SET colour = 'ROSE'
        WHERE id IN (:ids) AND colour = 'RED'
    """)
    suspend fun repairMisclassifiedRoseColours(ids: List<String>): Int

    @Update
    suspend fun update(wine: WineEntity)

    @Update
    suspend fun updateAll(wines: List<WineEntity>)

    @Query("DELETE FROM wines WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM wines WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM wines")
    suspend fun deleteAll()

    @Query("""
        SELECT * FROM wines
        WHERE lower(name) LIKE '%' || lower(:query) || '%'
           OR lower(producer) LIKE '%' || lower(:query) || '%'
        ORDER BY name ASC
    """)
    fun searchWines(query: String): Flow<List<WineEntity>>
}