package com.thahta166.expensetracker166

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.thahta166.expensetracker166.databinding.ActivityAddEditExpenseBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class AddEditExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditExpenseBinding
    private var existingExpense: Expense? = null
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)

    companion object {
        const val EXTRA_EXPENSE = "extra_expense"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        setupDatePicker()

        // Cek apakah ini mode edit atau tambah baru
        if (intent.hasExtra(EXTRA_EXPENSE)) {
            // REVISI FINAL: Menggunakan cara modern dan aman untuk mengambil Parcelable
            existingExpense = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(EXTRA_EXPENSE, Expense::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(EXTRA_EXPENSE)
            }

            title = getString(R.string.edit_expense)
            binding.btnSave.text = getString(R.string.update)
            populateUI()
        } else {
            title = getString(R.string.add_expense)
            binding.btnSave.text = getString(R.string.save)
        }

        binding.btnSave.setOnClickListener {
            saveExpense()
        }
    }

    private fun populateUI() {
        existingExpense?.let {
            binding.etAmount.setText(it.amount.toString())
            binding.etDescription.setText(it.name)
            binding.etDate.setText(it.date)

            val categories = resources.getStringArray(R.array.expense_categories)
            val categoryPosition = categories.indexOf(it.category)
            if (categoryPosition >= 0) {
                binding.spinnerCategory.setSelection(categoryPosition)
            }
        }
    }

    private fun setupSpinner() {
        ArrayAdapter.createFromResource(
            this,
            R.array.expense_categories,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCategory.adapter = adapter
        }
    }

    private fun setupDatePicker() {
        binding.etDate.isFocusable = false
        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            try {
                if (binding.etDate.text.isNotEmpty()) {
                    calendar.time = dateFormat.parse(binding.etDate.text.toString())!!
                }
            } catch (e: Exception) {
                // Gunakan tanggal hari ini jika parsing gagal
            }

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val newDate = Calendar.getInstance()
                    newDate.set(year, month, day)
                    binding.etDate.setText(dateFormat.format(newDate.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun saveExpense() {
        val amountText = binding.etAmount.text.toString().trim()
        val name = binding.etDescription.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()

        if (amountText.isEmpty() || name.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, getString(R.string.all_fields_required), Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, getString(R.string.invalid_amount), Toast.LENGTH_SHORT).show()
            return
        }

        val expenseToSave = existingExpense?.copy(
            name = name,
            amount = amount,
            category = category,
            date = date
        ) ?: Expense(
            id = UUID.randomUUID().toString(),
            name = name,
            amount = amount,
            category = category,
            date = date
        )

        val resultIntent = Intent().apply {
            putExtra(EXTRA_EXPENSE, expenseToSave)
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}
