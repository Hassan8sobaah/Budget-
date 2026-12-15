package mv.personal.mybudget
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import mv.personal.mybudget.domain.Calculations
import mv.personal.mybudget.ui.BudgetViewModel
class CalculationsTest {
 @Test fun monthEnd(){val x=Calculations.calculate(10000,9000,LocalDate.of(2026,2,28));assertEquals(1,x.daysLeft);assertEquals(1000,x.dailyRecommended)}
 @Test fun leapYear(){assertEquals(29,Calculations.calculate(10000,0,LocalDate.of(2028,2,1)).daysLeft)}
 @Test fun overspend(){val x=Calculations.calculate(10000,12000,LocalDate.of(2026,4,15));assertEquals(-2000,x.remaining);assertEquals(0,x.dailyRecommended)}
 @Test fun zeroBudget(){assertEquals(0.0,Calculations.calculate(0,0,LocalDate.of(2026,12,1)).percentRemaining,0.0)}
 @Test fun moneyValidation(){assertEquals(125000L,BudgetViewModel.parseMoney("1,250.00"));assertNull(BudgetViewModel.parseMoney("0"));assertNull(BudgetViewModel.parseMoney("1.234"))}
}
