package com.thahta166.expensetracker166

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Expense(
    val id: String,        // unik untuk edit/delete
    var name: String,
    var amount: Double,
    var category: String,
    var date: String
) : Parcelable
