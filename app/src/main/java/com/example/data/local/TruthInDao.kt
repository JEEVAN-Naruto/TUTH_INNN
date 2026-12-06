package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TruthInDao {
    @Query("SELECT * FROM products ORDER BY createdAtMillis DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    fun observeProductById(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>): List<Long>

    @Query("SELECT * FROM daily_logs ORDER BY loggedAtMillis DESC")
    fun observeAllDailyLogs(): Flow<List<DailyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLogs(logs: List<DailyLogEntity>)

    @Query("SELECT * FROM health_profile WHERE id = 1 LIMIT 1")
    fun observeHealthProfile(): Flow<HealthProfileEntity?>

    @Query("SELECT * FROM health_profile WHERE id = 1 LIMIT 1")
    suspend fun getHealthProfile(): HealthProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHealthProfile(profile: HealthProfileEntity)

    @Query("SELECT * FROM blacklisted_ingredients ORDER BY addedAtMillis DESC")
    fun observeBlacklistedIngredients(): Flow<List<BlacklistedIngredientEntity>>

    @Query("SELECT COUNT(*) FROM blacklisted_ingredients")
    suspend fun getBlacklistCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlacklistedIngredient(item: BlacklistedIngredientEntity): Long

    @Query("DELETE FROM blacklisted_ingredients WHERE LOWER(ingredientName) = LOWER(:name)")
    suspend fun deleteBlacklistedByName(name: String)
}
