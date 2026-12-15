package mv.personal.mybudget.data
import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
class BudgetRepository @Inject constructor(private val dao:BudgetDao){
 fun budget(y:Int,m:Int)=dao.budget(y,m)
 fun transactions(start:Long,end:Long)=dao.transactions(start,end)
 fun categories()=dao.categories()
 fun shops()=dao.shops()
 suspend fun saveBudget(b:BudgetEntity)=dao.saveBudget(b)
 suspend fun add(t:TransactionEntity)=dao.addTransaction(t)
 suspend fun update(t:TransactionEntity)=dao.updateTransaction(t)
 suspend fun delete(t:TransactionEntity)=dao.deleteTransaction(t)
 suspend fun seed(){ listOf("Food","Transport","Bills","Shopping","Health","Other").forEach { dao.addCategory(CategoryEntity(name=it,isDefault=true)) } }
 suspend fun rememberShop(name:String,categoryId:Long?){ val key=name.trim().lowercase();if(key.isEmpty())return;val existing=dao.shop(key);if(existing==null)dao.addShop(ShopEntity(name=name.trim(),normalizedName=key,defaultCategoryId=categoryId)) else dao.updateShop(existing.copy(defaultCategoryId=categoryId)) }
}
@Module @InstallIn(SingletonComponent::class) object DatabaseModule {
 @Provides @Singleton fun database(@ApplicationContext context:Context):BudgetDatabase=Room.databaseBuilder(context,BudgetDatabase::class.java,"my_budget.db").build()
 @Provides fun dao(db:BudgetDatabase)=db.dao()
}
