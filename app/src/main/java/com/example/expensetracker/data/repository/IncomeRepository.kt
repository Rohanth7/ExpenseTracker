package com.example.expensetracker.data.repository

import com.example.expensetracker.ui.screens.expenses.Tags
import android.content.Context
import com.example.expensetracker.data.db.dao.IncomeDao
import com.example.expensetracker.data.db.dao.RecurringIncomeDao
import com.example.expensetracker.data.db.entity.Income
import com.example.expensetracker.data.db.entity.RecurringIncome
import com.example.expensetracker.data.db.entity.RecurringIncomeMonth
import kotlinx.coroutines.flow.Flow

/** Income records and recurring income. */
class IncomeRepository(private val dao: IncomeDao, private val recurringDao: RecurringIncomeDao, private val context: Context) {
    val allIncomes: Flow<List<Income>> = dao.getAll()
    val allRecurring: Flow<List<RecurringIncome>> = recurringDao.getAll()
    val allMonths: Flow<List<RecurringIncomeMonth>> = recurringDao.getMonths()

    // Tags are saved clean, like expenses' (Tags.normalize).
    private fun Income.clean() = copy(tags = Tags.normalize(tags))

    suspend fun insert(income: Income): Long = dao.insert(income.clean())
    suspend fun update(income: Income) { dao.update(income.clean()) }
    suspend fun delete(income: Income) { dao.delete(income) }

    suspend fun insertRecurring(r: RecurringIncome): Long = recurringDao.insert(r)
    suspend fun updateRecurring(r: RecurringIncome) { recurringDao.update(r) }
    /** Its logged income stays (see [RecurringIncomeDao.deleteKeepingIncome]). */
    suspend fun deleteRecurring(r: RecurringIncome) { recurringDao.deleteKeepingIncome(r) }

    /** All the income tables (Reset everything). */
    suspend fun deleteAll() {
        dao.deleteAll()
        recurringDao.deleteAll()
        recurringDao.deleteAllMonths()
    }
}
