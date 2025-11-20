package com.thahta166.expensetracker166

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ExpenseStorage {

    private const val PREF_NAME = "my_expense_prefs"
    private const val KEY_EXPENSES = "expenses_json"

    private val gson = Gson()

    fun saveExpenses(context: Context, expenses: List<Expense>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(expenses)
        prefs.edit().putString(KEY_EXPENSES, json).apply()
    }

    fun loadExpenses(context: Context): MutableList<Expense> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_EXPENSES, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<List<Expense>>() {}.type
            val list: List<Expense> = gson.fromJson(json, type) ?: emptyList()
            list.toMutableList()
        } catch (e: Exception) {
            // Jika parsing gagal, datanya korup. Hapus data korup tersebut.
            prefs.edit().remove(KEY_EXPENSES).apply()
            // Kembalikan list kosong untuk sesi ini.
            mutableListOf()
        }
    }
}
