package mv.personal.mybudget.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import mv.personal.mybudget.data.*
import mv.personal.mybudget.domain.*
import java.time.*
import javax.inject.Inject
@HiltViewModel class BudgetViewModel @Inject constructor(private val repo:BudgetRepository):ViewModel(){
 private val month=MutableStateFlow(YearMonth.now())
 val selectedMonth=month.asStateFlow()
 val budget=month.flatMapLatest{repo.budget(it.year,it.monthValue)}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),null)
 val transactions=month.flatMapLatest{ val start=it.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();val end=it.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();repo.transactions(start,end) }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val categories=repo.categories().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val shops=repo.shops().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 init { viewModelScope.launch { repo.seed() } }
 fun saveBudget(amount:String){val cents=parseMoney(amount)?:return;viewModelScope.launch{val old=budget.value;val m=month.value;repo.saveBudget(BudgetEntity(id=old?.id?:0,year=m.year,month=m.monthValue,amount=cents,rolloverChoice=old?.rolloverChoice?:"IGNORE",carriedOver=old?.carriedOver?:0))}}
 fun add(amount:String,shop:String,categoryId:Long?,date:LocalDateTime=LocalDateTime.now()){val cents=parseMoney(amount)?:return;viewModelScope.launch {repo.rememberShop(shop,categoryId);repo.add(TransactionEntity(amount=cents,shopNameRaw=shop.trim().ifEmpty { "Unknown shop" },categoryId=categoryId,dateTime=date.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()))}}
 fun delete(t:TransactionEntity){viewModelScope.launch{repo.delete(t)}}
 fun update(t:TransactionEntity){viewModelScope.launch{repo.rememberShop(t.shopNameRaw,t.categoryId);repo.update(t)}}
 fun setMonth(value:YearMonth){month.value=value}
 companion object {fun parseMoney(text:String):Long? {val cleaned=text.replace(",","").trim();val value=cleaned.toBigDecimalOrNull()?:return null;if(value<=java.math.BigDecimal.ZERO)return null;return try{value.movePointRight(2).setScale(0,java.math.RoundingMode.UNNECESSARY).longValueExact()}catch(_:Exception){null}}}
}
