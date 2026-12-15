package mv.personal.mybudget.domain
import java.time.LocalDate
import kotlin.math.max
// Monetary values are stored as integer laari (1 MVR = 100 laari).
data class BudgetStats(val spent:Long,val remaining:Long,val daysPassed:Int,val daysLeft:Int,val dailyAverage:Long,val dailyRecommended:Long,val percentRemaining:Double,val forecastEnd:Long,val usedFraction:Float)
object Calculations {
 fun calculate(budget:Long,spent:Long,today:LocalDate):BudgetStats {
  val passed=today.dayOfMonth;val left=today.lengthOfMonth()-passed+1
  val average=spent/passed
  val remaining=budget-spent
  return BudgetStats(spent,remaining,passed,left,average,max(0L,remaining/left),if(budget>0)remaining.toDouble()/budget else 0.0,spent+average*(today.lengthOfMonth()-passed),if(budget>0)(spent.toDouble()/budget).toFloat().coerceIn(0f,1f) else 0f)
 }
}
