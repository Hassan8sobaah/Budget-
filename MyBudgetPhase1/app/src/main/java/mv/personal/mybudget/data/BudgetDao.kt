package mv.personal.mybudget.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface BudgetDao {
 @Query("SELECT * FROM budgets WHERE year=:year AND month=:month LIMIT 1") fun budget(year:Int,month:Int):Flow<BudgetEntity?>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun saveBudget(value:BudgetEntity):Long
 @Query("SELECT * FROM transactions WHERE dateTime >= :start AND dateTime < :end ORDER BY dateTime DESC") fun transactions(start:Long,end:Long):Flow<List<TransactionEntity>>
 @Insert suspend fun addTransaction(value:TransactionEntity):Long
 @Update suspend fun updateTransaction(value:TransactionEntity)
 @Delete suspend fun deleteTransaction(value:TransactionEntity)
 @Query("SELECT * FROM categories ORDER BY id") fun categories():Flow<List<CategoryEntity>>
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun addCategory(value:CategoryEntity):Long
 @Query("SELECT * FROM shops WHERE normalizedName=:name LIMIT 1") suspend fun shop(name:String):ShopEntity?
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun addShop(value:ShopEntity):Long
 @Update suspend fun updateShop(value:ShopEntity)
 @Query("SELECT * FROM shops ORDER BY name") fun shops():Flow<List<ShopEntity>>
}
