package com.example.counter

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.counter.R


class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel


    private lateinit var spinnerCrypto: Spinner
    private lateinit var spinnerFiat: Spinner
    private lateinit var btnUpdate: Button
    private lateinit var tvCurrentPrice: TextView
    private lateinit var lvHistory: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        initViews()
        setupSpinners()
        observeViewModel()
    }

    private fun initViews() {
        spinnerCrypto = findViewById(R.id.spinnerCrypto)
        spinnerFiat = findViewById(R.id.spinnerFiat)
        btnUpdate = findViewById(R.id.btnUpdate)
        tvCurrentPrice = findViewById(R.id.tvCurrentPrice)
        lvHistory = findViewById(R.id.lvHistory)

        val historyAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            mutableListOf<String>()
        )
        lvHistory.adapter = historyAdapter

        btnUpdate.setOnClickListener {
            val crypto = spinnerCrypto.selectedItem.toString()
            val fiat = spinnerFiat.selectedItem.toString()
            viewModel.fetchPrice(crypto, fiat)
        }

        observeViewModelData(historyAdapter)
    }

    private fun setupSpinners() {
        val cryptoList = listOf("BTC", "ETH", "LTC", "XRP", "BCH")
        val cryptoAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cryptoList
        )
        cryptoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCrypto.adapter = cryptoAdapter

        val fiatList = listOf("USD", "EUR", "GBP", "JPY", "CNY")
        val fiatAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            fiatList
        )
        fiatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFiat.adapter = fiatAdapter
    }

    private fun observeViewModel() {
        // логика в observeViewModelData()
    }

    private fun observeViewModelData(historyAdapter: ArrayAdapter<String>) {
        viewModel.currentPrice.observe(this) { price ->
            tvCurrentPrice.text = "Текущая цена: $price"
        }

        viewModel.priceHistory.observe(this) { history ->
            historyAdapter.clear()
            historyAdapter.addAll(history)
            historyAdapter.notifyDataSetChanged()
        }

        viewModel.error.observe(this) { errorMsg ->
            errorMsg?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            btnUpdate.isEnabled = !loading
            btnUpdate.text = if (loading) "Загрузка..." else "Обновить котировку"
        }
    }
}
