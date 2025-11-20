package com.thahta166.expensetracker166

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.thahta166.expensetracker166.R
import java.util.Locale

class ExpenseAdapter(
    private val items: MutableList<Expense>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    interface OnItemClickListener {
        fun onEdit(expense: Expense)
        fun onDelete(expense: Expense)
    }

    inner class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvCategoryAndDate: TextView = itemView.findViewById(R.id.tvCategoryAndDate)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val btnEdit: TextView = itemView.findViewById(R.id.btnEdit)
        val btnDelete: TextView = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = items[position]
        holder.tvName.text = expense.name
        holder.tvCategoryAndDate.text = "${expense.category} • ${expense.date}"
        holder.tvAmount.text = formatRupiah(expense.amount)

        holder.btnEdit.setOnClickListener {
            listener.onEdit(expense)
        }
        holder.btnDelete.setOnClickListener {
            listener.onDelete(expense)
        }
    }

    override fun getItemCount(): Int = items.size

    private fun formatRupiah(amount: Double): String {
        // simple format: Rp xxx.xxx
        return "Rp " + String.format(Locale.US, "%,.0f", amount).replace(',', '.')
    }
}
