package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "categories",
    indices = [Index(value = ["slug"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val slug: String,
    val nameFr: String,
    val nameAr: String,
    val subtitleFr: String = "",
    val heroImagePath: String = "",
    val sortOrder: Int = 0,
    val isVisible: Boolean = true
)

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val nameFr: String,
    val nameAr: String = "",
    val descriptionFr: String = "",
    val priceMad: Int,
    val imagePath: String = "",
    val portionLabel: String = "",
    val isAvailable: Boolean = true,
    val needsReview: Boolean = false,
    val reviewNote: String = "",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "orders",
    indices = [Index(value = ["orderNumber"], unique = true)]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val orderType: String,
    val tableNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val status: String,
    val totalMad: Int,
    val generalNote: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val productImagePath: String = "",
    val unitPriceMad: Int,
    val quantity: Int,
    val note: String = ""
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
)

data class TopProductStat(
    val productName: String,
    val totalQty: Int,
    val totalRevenue: Int
)

data class CartLine(
    val key: String,
    val product: ProductEntity,
    val quantity: Int,
    val note: String = ""
) {
    val lineTotalMad: Int get() = product.priceMad * quantity
}
