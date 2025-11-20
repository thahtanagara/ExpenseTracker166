package com.thahta166.expensetracker166

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.thahta166.expensetracker166.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity(), ExpenseAdapter.OnItemClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ExpenseAdapter
    private val expenses: MutableList<Expense> = mutableListOf()

    private val addEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                // REVISI FINAL: Menggunakan cara modern dan aman untuk menerima Parcelable
                val expense = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    data.getParcelableExtra(AddEditExpenseActivity.EXTRA_EXPENSE, Expense::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    data.getParcelableExtra(AddEditExpenseActivity.EXTRA_EXPENSE)
                }
                expense?.let {
                    processExpenseResult(it)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load data dari SharedPreferences
        expenses.addAll(ExpenseStorage.loadExpenses(this))

        adapter = ExpenseAdapter(expenses, this)
        binding.rvExpenses.layoutManager = LinearLayoutManager(this)
        binding.rvExpenses.adapter = adapter

        updateTotal()

        binding.fabAddExpense.setOnClickListener {
            val intent = Intent(this, AddEditExpenseActivity::class.java)
            addEditLauncher.launch(intent)
        }
    }

    private fun processExpenseResult(expense: Expense) {
        val index = expenses.indexOfFirst { it.id == expense.id }

        if (index != -1) {
            // Mode Edit: Update item yang ada
            expenses[index] = expense
            adapter.notifyItemChanged(index)
            Toast.makeText(this, "Transaksi diperbarui", Toast.LENGTH_SHORT).show()
        } else {
            // Mode Tambah: Tambah item baru di posisi paling atas
            expenses.add(0, expense)
            adapter.notifyItemInserted(0)
            binding.rvExpenses.scrollToPosition(0)
            Toast.makeText(this, "Transaksi ditambahkan", Toast.LENGTH_SHORT).show()
        }

        updateTotal()
        saveData()
    }

    private fun updateTotal() {
        val total = expenses.sumOf { it.amount }
        val formattedTotal = String.format(Locale.GERMAN, "%,.0f", total)
        binding.tvTotalExpense.text = "Total Pengeluaran: Rp $formattedTotal"
    }

    private fun saveData() {
        ExpenseStorage.saveExpenses(this, expenses)
    }

    override fun onEdit(expense: Expense) {
        val intent = Intent(this, AddEditExpenseActivity::class.java).apply {
            putExtra(AddEditExpenseActivity.EXTRA_EXPENSE, expense)
        }
        addEditLauncher.launch(intent)
    }

    override fun onDelete(expense: Expense) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi '${expense.name}'?")
            .setPositiveButton("Hapus") { _, _ ->
                val index = expenses.indexOfFirst { it.id == expense.id }
                if (index != -1) {
                    expenses.removeAt(index)
                    adapter.notifyItemRemoved(index)
                    updateTotal()
                    saveData()
                    Toast.makeText(this, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
