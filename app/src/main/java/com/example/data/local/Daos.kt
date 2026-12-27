package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllOnce(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("SELECT id FROM categories WHERE slug = :slug LIMIT 1")
    suspend fun getIdBySlug(slug: String): Long?
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY categoryId ASC, sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE needsReview = 1 ORDER BY categoryId ASC, sortOrder ASC")
    fun observeNeedsReview(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY categoryId ASC, sortOrder ASC, id ASC")
    suspend fun getAllOnce(): List<ProductEntity>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("UPDATE products SET isAvailable = :available WHERE id = :productId")
    suspend fun setAvailability(productId: Long, available: Boolean)

    @Query("UPDATE products SET needsReview = 0, reviewNote = '' WHERE id = :productId")
    suspend fun markReviewed(productId: Long)
}

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeAllOrdersWithItems(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE status != 'ANNULE' ORDER BY createdAtMillis DESC")
    fun observeActiveAndPastOrders(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    suspend fun getAllOrdersWithItemsOnce(): List<OrderWithItems>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderWithItemsById(orderId: Long): OrderWithItems?

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET status = :status, updatedAtMillis = :updatedAt WHERE id = :orderId")
    suspend fun updateStatus(orderId: Long, status: String, updatedAt: Long)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrder(orderId: Long)

    @Query(
        """
        SELECT oi.productName AS productName,
               SUM(oi.quantity) AS totalQty,
               SUM(oi.quantity * oi.unitPriceMad) AS totalRevenue
        FROM order_items oi
        INNER JOIN orders o ON o.id = oi.orderId
        WHERE o.status != 'ANNULE'
        GROUP BY oi.productName
        ORDER BY totalQty DESC
        LIMIT :limit
        """
    )
    fun observeTopProducts(limit: Int = 8): Flow<List<TopProductStat>>
}
