package com.example.data.repository

import com.example.data.local.CartLine
import com.example.data.local.CategoryDao
import com.example.data.local.CategoryEntity
import com.example.data.local.MenuSeeder
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemEntity
import com.example.data.local.OrderWithItems
import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.local.TopProductStat
import com.example.data.model.OrderStatus
import com.example.data.model.OrderType
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class PosRepository(
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val orderDao: OrderDao
) {
    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val products: Flow<List<ProductEntity>> = productDao.observeAll()
    val reviewProducts: Flow<List<ProductEntity>> = productDao.observeNeedsReview()
    val orders: Flow<List<OrderWithItems>> = orderDao.observeAllOrdersWithItems()
    val topProducts: Flow<List<TopProductStat>> = orderDao.observeTopProducts(10)

    suspend fun ensureSeeded() {
        MenuSeeder.ensureSeeded(categoryDao, productDao)
    }

    suspend fun createOrder(
        lines: List<CartLine>,
        orderType: OrderType,
        tableNumber: String,
        customerName: String,
        customerPhone: String,
        generalNote: String
    ): OrderWithItems {
        val now = System.currentTimeMillis()
        val count = orderDao.countOrders()
        val orderNumber = String.format(Locale.US, "YN-%04d", count + 1)
        val total = lines.sumOf { it.lineTotalMad }

        val order = OrderEntity(
            orderNumber = orderNumber,
            orderType = orderType.name,
            tableNumber = if (orderType == OrderType.SUR_PLACE) tableNumber.trim() else "",
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            status = OrderStatus.NOUVEAU.name,
            totalMad = total,
            generalNote = generalNote.trim(),
            createdAtMillis = now,
            updatedAtMillis = now
        )
        val orderId = orderDao.insertOrder(order)
        val items = lines.map { line ->
            OrderItemEntity(
                orderId = orderId,
                productId = line.product.id,
                productName = line.product.nameFr,
                productImagePath = line.product.imagePath,
                unitPriceMad = line.product.priceMad,
                quantity = line.quantity,
                note = line.note.trim()
            )
        }
        orderDao.insertItems(items)
        return OrderWithItems(order = order.copy(id = orderId), items = items)
    }

    suspend fun updateOrderStatus(orderId: Long, status: OrderStatus) {
        orderDao.updateStatus(orderId, status.name, System.currentTimeMillis())
    }

    suspend fun addOrUpdateProduct(product: ProductEntity) {
        if (product.id == 0L) productDao.insert(product) else productDao.update(product)
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.delete(product)
    }

    suspend fun setProductAvailability(productId: Long, available: Boolean) {
        productDao.setAvailability(productId, available)
    }

    suspend fun markProductReviewed(productId: Long) {
        productDao.markReviewed(productId)
    }

    suspend fun addOrUpdateCategory(category: CategoryEntity) {
        if (category.id == 0L) categoryDao.insert(category) else categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.delete(category)
    }

    suspend fun exportBackupJson(): String {
        val cats = categoryDao.getAllOnce()
        val prods = productDao.getAllOnce()
        val ords = orderDao.getAllOrdersWithItemsOnce()

        val root = JSONObject().apply {
            put("app", MenuSeeder.RESTAURANT_NAME)
            put("exportedAt", System.currentTimeMillis())
            put("categories", JSONArray().apply {
                cats.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("slug", c.slug)
                        put("nameFr", c.nameFr)
                        put("nameAr", c.nameAr)
                        put("subtitleFr", c.subtitleFr)
                        put("isVisible", c.isVisible)
                    })
                }
            })
            put("products", JSONArray().apply {
                prods.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("categoryId", p.categoryId)
                        put("nameFr", p.nameFr)
                        put("priceMad", p.priceMad)
                        put("descriptionFr", p.descriptionFr)
                        put("isAvailable", p.isAvailable)
                        put("needsReview", p.needsReview)
                    })
                }
            })
            put("orders", JSONArray().apply {
                ords.forEach { o ->
                    put(JSONObject().apply {
                        put("orderNumber", o.order.orderNumber)
                        put("type", o.order.orderType)
                        put("status", o.order.status)
                        put("totalMad", o.order.totalMad)
                        put("table", o.order.tableNumber)
                        put("customer", o.order.customerName)
                        put("phone", o.order.customerPhone)
                        put("createdAt", o.order.createdAtMillis)
                        put("items", JSONArray().apply {
                            o.items.forEach { it ->
                                put(JSONObject().apply {
                                    put("name", it.productName)
                                    put("qty", it.quantity)
                                    put("unitPriceMad", it.unitPriceMad)
                                    put("note", it.note)
                                })
                            }
                        })
                    })
                }
            })
        }
        return root.toString(2)
    }
}
