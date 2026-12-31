package com.example.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "products",
    indices = [Index(value = ["barcode"]), Index(value = ["name"])]
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameKn: String,
    val brand: String,
    val barcode: String,
    val categoryName: String,
    val unit: String,
    val priceInr: Double,
    val mrpInr: Double,
    val stock: Int,
    val description: String,
    val descriptionKn: String,
    val isLooseGrocery: Boolean,
    val isPopular: Boolean,
    val isRecommended: Boolean
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val name: String,
    val nameKn: String,
    val brand: String,
    val barcode: String,
    val categoryName: String,
    val unitLabel: String,
    val unitPriceInr: Double,
    val mrpInr: Double,
    val quantity: Int,
    val isLooseGrocery: Boolean,
    val weightKg: Double?
)

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["timestampMillis"])]
)
data class PurchaseTransactionEntity(
    @PrimaryKey val txId: String,
    val storeName: String,
    val storeLocation: String,
    val timestampMillis: Long,
    val expiresAtMillis: Long,
    val itemsJson: String,
    val subtotalInr: Double,
    val taxInr: Double,
    val discountInr: Double,
    val finalTotalInr: Double,
    val totalItemCount: Int,
    val paymentMethodName: String,
    val exitStatusName: String,
    val qrPayload: String
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["timestampMillis"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val typeName: String,
    val isRead: Boolean
)

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductEntity>)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items")
    suspend fun getAllCartItemsOnce(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
    suspend fun getCartItemById(id: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeAllTransactions(): Flow<List<PurchaseTransactionEntity>>

    @Query("SELECT * FROM transactions WHERE txId = :txId LIMIT 1")
    suspend fun getByTxId(txId: String): PurchaseTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: PurchaseTransactionEntity)

    @Query("UPDATE transactions SET exitStatusName = :statusName WHERE txId = :txId")
    suspend fun updateExitStatus(txId: String, statusName: String)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestampMillis DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()
}

@Entity(
    tableName = "shopping_list_items",
    indices = [Index(value = ["linkedProductId"]), Index(value = ["createdAtMillis"])]
)
data class ShoppingListItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val linkedProductId: String?,
    val quantityHint: String,
    val isChecked: Boolean,
    val createdAtMillis: Long
)

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_list_items ORDER BY isChecked ASC, createdAtMillis DESC")
    fun observeShoppingList(): Flow<List<ShoppingListItemEntity>>

    @Query("SELECT * FROM shopping_list_items WHERE isChecked = 0")
    suspend fun getUncheckedItems(): List<ShoppingListItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: ShoppingListItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ShoppingListItemEntity>)

    @Query("UPDATE shopping_list_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: String, checked: Boolean)

    @Query("DELETE FROM shopping_list_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM shopping_list_items WHERE isChecked = 1")
    suspend fun clearChecked()

    @Query("DELETE FROM shopping_list_items")
    suspend fun clearAll()
}

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        PurchaseTransactionEntity::class,
        NotificationEntity::class,
        ShoppingListItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class QuickPayDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun shoppingListDao(): ShoppingListDao

    companion object {
        @Volatile
        private var INSTANCE: QuickPayDatabase? = null

        fun getInstance(context: Context): QuickPayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuickPayDatabase::class.java,
                    "quickpay_local.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
