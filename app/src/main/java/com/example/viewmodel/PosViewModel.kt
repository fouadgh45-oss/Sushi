package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartLine
import com.example.data.local.CategoryEntity
import com.example.data.local.OrderWithItems
import com.example.data.local.PreferencesManager
import com.example.data.local.ProductEntity
import com.example.data.local.TopProductStat
import com.example.data.local.YanisushiDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.OrderStatus
import com.example.data.model.OrderType
import com.example.data.repository.PosRepository
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

data class DailyStats(
    val revenueMad: Int = 0,
    val ordersCount: Int = 0,
    val averageTicketMad: Int = 0
)

class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = YanisushiDatabase.getInstance(application)
    private val repository = PosRepository(db.categoryDao(), db.productDao(), db.orderDao())
    private val prefs = PreferencesManager(application)

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.FR)

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviewProducts: StateFlow<List<ProductEntity>> = repository.reviewProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderWithItems>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topProducts: StateFlow<List<TopProductStat>> = repository.topProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyStats: StateFlow<DailyStats> = orders.combine(MutableStateFlow(Unit)) { list, _ ->
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayValid = list.filter {
            it.order.createdAtMillis >= startOfDay && it.order.status != OrderStatus.ANNULE.name
        }
        val rev = todayValid.sumOf { it.order.totalMad }
        val cnt = todayValid.size
        DailyStats(
            revenueMad = rev,
            ordersCount = cnt,
            averageTicketMad = if (cnt > 0) rev / cnt else 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyStats())

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cart = MutableStateFlow<List<CartLine>>(emptyList())
    val cart: StateFlow<List<CartLine>> = _cart.asStateFlow()

    private val _orderType = MutableStateFlow(OrderType.SUR_PLACE)
    val orderType: StateFlow<OrderType> = _orderType.asStateFlow()

    private val _tableNumber = MutableStateFlow("")
    val tableNumber: StateFlow<String> = _tableNumber.asStateFlow()

    private val _customerName = MutableStateFlow("")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _generalNote = MutableStateFlow("")
    val generalNote: StateFlow<String> = _generalNote.asStateFlow()

    private val _activeInvoice = MutableStateFlow<OrderWithItems?>(null)
    val activeInvoice: StateFlow<OrderWithItems?> = _activeInvoice.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val isSeeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    fun selectCategory(id: Long?) {
        _selectedCategoryId.value = id
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun addProductToCart(product: ProductEntity) {
        if (!product.isAvailable) return
        _cart.update { lines ->
            val existingIndex = lines.indexOfFirst { it.product.id == product.id && it.note.isBlank() }
            if (existingIndex >= 0) {
                lines.toMutableList().apply {
                    val current = this[existingIndex]
                    this[existingIndex] = current.copy(quantity = current.quantity + 1)
                }
            } else {
                lines + CartLine(key = UUID.randomUUID().toString(), product = product, quantity = 1)
            }
        }
    }

    fun incrementCartLine(key: String) {
        _cart.update { lines ->
            lines.map { if (it.key == key) it.copy(quantity = it.quantity + 1) else it }
        }
    }

    fun decrementCartLine(key: String) {
        _cart.update { lines ->
            lines.mapNotNull {
                if (it.key == key) {
                    if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
                } else it
            }
        }
    }

    fun removeCartLine(key: String) {
        _cart.update { lines -> lines.filterNot { it.key == key } }
    }

    fun updateCartLineNote(key: String, note: String) {
        _cart.update { lines ->
            lines.map { if (it.key == key) it.copy(note = note.trim()) else it }
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
        _tableNumber.value = ""
        _customerName.value = ""
        _customerPhone.value = ""
        _generalNote.value = ""
    }

    fun setOrderType(type: OrderType) {
        _orderType.value = type
    }

    fun setTableNumber(value: String) {
        _tableNumber.value = value
    }

    fun setCustomerName(value: String) {
        _customerName.value = value
    }

    fun setCustomerPhone(value: String) {
        _customerPhone.value = value
    }

    fun setGeneralNote(value: String) {
        _generalNote.value = value
    }

    fun confirmOrder(successToast: String, onDone: () -> Unit = {}) {
        val currentLines = _cart.value
        if (currentLines.isEmpty()) return
        viewModelScope.launch {
            val created = repository.createOrder(
                lines = currentLines,
                orderType = _orderType.value,
                tableNumber = _tableNumber.value,
                customerName = _customerName.value,
                customerPhone = _customerPhone.value,
                generalNote = _generalNote.value
            )
            clearCart()
            _activeInvoice.value = created
            _toastMessage.value = successToast
            onDone()
        }
    }

    fun openInvoice(orderWithItems: OrderWithItems) {
        _activeInvoice.value = orderWithItems
    }

    fun dismissInvoice() {
        _activeInvoice.value = null
    }

    fun updateOrderStatus(orderId: Long, status: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.addOrUpdateProduct(product)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun toggleProductAvailability(product: ProductEntity) {
        viewModelScope.launch {
            repository.setProductAvailability(product.id, !product.isAvailable)
        }
    }

    fun markReviewed(productId: Long) {
        viewModelScope.launch {
            repository.markProductReviewed(productId)
        }
    }

    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.addOrUpdateCategory(category)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    suspend fun importPickedImage(uri: Uri): String? {
        return ImageStorageHelper.copyPickedImageToInternalStorage(getApplication(), uri)
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(lang)
        }
    }

    suspend fun buildBackupJson(): String = repository.exportBackupJson()

    fun consumeToast() {
        _toastMessage.value = null
    }
}
