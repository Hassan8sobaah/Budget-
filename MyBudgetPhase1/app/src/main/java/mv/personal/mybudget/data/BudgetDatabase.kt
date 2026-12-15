package mv.personal.mybudget.data
import androidx.room.*
@Database(entities=[BudgetEntity::class,TransactionEntity::class,ShopEntity::class,CategoryEntity::class,BillEntity::class,BillItemEntity::class,SmsLogEntity::class],version=1,exportSchema=true)
abstract class BudgetDatabase:RoomDatabase(){ abstract fun dao():BudgetDao }
