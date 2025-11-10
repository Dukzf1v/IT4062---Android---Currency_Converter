package com.example.calculator

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var etFromAmount: EditText
    private lateinit var etToAmount: EditText
    private lateinit var tvLastUpdate: TextView

    // Tỷ giá cố định (so với USD)
    private val exchangeRates = mapOf(
        "USD" to 1.0,      // US Dollar
        "EUR" to 0.85,     // Euro
        "GBP" to 0.73,     // British Pound
        "JPY" to 110.0,    // Japanese Yen
        "CAD" to 1.25,     // Canadian Dollar
        "AUD" to 1.35,     // Australian Dollar
        "CHF" to 0.92,     // Swiss Franc
        "CNY" to 6.45,     // Chinese Yuan
        "INR" to 74.0,     // Indian Rupee
        "KRW" to 1150.0,   // South Korean Won
        "VND" to 23000.0   // Vietnamese Dong
    )

    private var isUpdatingFrom = false
    private var isUpdatingTo = false
    private var lastConversionDirection = true // true: from→to, false: to→from

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupSpinners()
        setupTextWatchers()
        performConversion(true) // Khởi tạo chuyển đổi ban đầu
    }

    private fun initViews() {
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        etFromAmount = findViewById(R.id.etFromAmount)
        etToAmount = findViewById(R.id.etToAmount)
        tvLastUpdate = findViewById(R.id.tvLastUpdate)
    }

    private fun setupSpinners() {
        val currencies = exchangeRates.keys.toList()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Đặt USD làm mặc định cho From và EUR cho To
        spinnerFrom.setSelection(currencies.indexOf("USD"))
        spinnerTo.setSelection(currencies.indexOf("EUR"))

        // Thêm listener cho spinner
        spinnerFrom.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                performConversion(lastConversionDirection)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        spinnerTo.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                performConversion(lastConversionDirection)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun setupTextWatchers() {
        etFromAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!isUpdatingTo && s != null && s.isNotEmpty() && etFromAmount.hasFocus()) {
                    lastConversionDirection = true
                    performConversion(true)
                } else if (s != null && s.isEmpty() && etFromAmount.hasFocus()) {
                    // Xóa nội dung khi ô nhập trống
                    isUpdatingTo = true
                    etToAmount.setText("")
                    isUpdatingTo = false
                }
            }
        })

        etToAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!isUpdatingFrom && s != null && s.isNotEmpty() && etToAmount.hasFocus()) {
                    lastConversionDirection = false
                    performConversion(false)
                } else if (s != null && s.isEmpty() && etToAmount.hasFocus()) {
                    // Xóa nội dung khi ô nhập trống
                    isUpdatingFrom = true
                    etFromAmount.setText("")
                    isUpdatingFrom = false
                }
            }
        })
    }

    private fun performConversion(fromTo: Boolean) {
        try {
            if (fromTo) {
                // Chuyển đổi từ From sang To
                val fromCurrency = spinnerFrom.selectedItem as String
                val toCurrency = spinnerTo.selectedItem as String
                val amountText = etFromAmount.text.toString()

                if (amountText.isEmpty()) {
                    etToAmount.setText("")
                    return
                }

                val amount = amountText.toDouble()
                val result = convertCurrency(amount, fromCurrency, toCurrency)

                isUpdatingTo = true
                etToAmount.setText(formatNumber(result))
                isUpdatingTo = false
            } else {
                // Chuyển đổi từ To sang From
                val fromCurrency = spinnerFrom.selectedItem as String
                val toCurrency = spinnerTo.selectedItem as String
                val amountText = etToAmount.text.toString()

                if (amountText.isEmpty()) {
                    etFromAmount.setText("")
                    return
                }

                val amount = amountText.toDouble()
                val result = convertCurrency(amount, toCurrency, fromCurrency)

                isUpdatingFrom = true
                etFromAmount.setText(formatNumber(result))
                isUpdatingFrom = false
            }
        } catch (e: NumberFormatException) {
            // Xử lý lỗi định dạng số
            if (fromTo) {
                isUpdatingTo = true
                etToAmount.setText("")
                isUpdatingTo = false
            } else {
                isUpdatingFrom = true
                etFromAmount.setText("")
                isUpdatingFrom = false
            }
        }
    }

    private fun convertCurrency(amount: Double, fromCurrency: String, toCurrency: String): Double {
        val fromRate = exchangeRates[fromCurrency] ?: 1.0
        val toRate = exchangeRates[toCurrency] ?: 1.0

        // Chuyển đổi qua USD trung gian
        val amountInUSD = amount / fromRate
        return amountInUSD * toRate
    }

    private fun formatNumber(number: Double): String {
        return if (number % 1 == 0.0) {
            number.toInt().toString()
        } else {
            // Giới hạn 6 chữ số thập phân và loại bỏ số 0 thừa
            var formatted = String.format("%.6f", number)
            while (formatted.contains('.') && (formatted.endsWith('0') || formatted.endsWith('.'))) {
                formatted = formatted.removeSuffix("0")
            }
            if (formatted.endsWith('.')) {
                formatted = formatted.removeSuffix(".")
            }
            formatted
        }
    }
}