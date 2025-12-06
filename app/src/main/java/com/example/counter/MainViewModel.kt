package com.example.counter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel для управления состоянием главного экрана
 * Отвечает за загрузку котировок и хранение истории
 */
class MainViewModel : ViewModel() {

    // Репозиторий для работы с API
    private val priceRepository = PriceRepository()

    // LiveData для текущей цены
    private val _currentPrice = MutableLiveData<String>()
    val currentPrice: LiveData<String> get() = _currentPrice

    // LiveData для истории котировок
    private val _priceHistory = MutableLiveData<List<String>>(emptyList())
    val priceHistory: LiveData<List<String>> get() = _priceHistory

    // LiveData для ошибок
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    // LiveData для состояния загрузки
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    // Внутренний список для хранения истории
    private val historyList = mutableListOf<String>()

    /**
     * Получает котировку для выбранной пары валют
     * @param crypto - криптовалюта (BTC, ETH и т.д.)
     * @param fiat - фиатная валюта (USD, EUR и т.д.)
     */
    fun fetchPrice(crypto: String, fiat: String) {
        // Устанавливаем состояние загрузки
        _isLoading.value = true
        _error.value = null

        // Запускаем корутину для асинхронной загрузки
        viewModelScope.launch {
            try {
                // Получаем цену из репозитория
                val price = priceRepository.getPrice(crypto, fiat)

                // Форматируем цену с двумя знаками после запятой
                val formattedPrice = String.format("%.2f", price)
                _currentPrice.value = "$formattedPrice $fiat"

                // Добавляем запись в историю
                val timestamp = SimpleDateFormat(
                    "dd.MM.yyyy HH:mm:ss",
                    Locale.getDefault()
                ).format(Date())

                val historyEntry = "$timestamp: $crypto/$fiat = $formattedPrice $fiat"

                // Добавляем в начало списка (новые записи сверху)
                historyList.add(0, historyEntry)

                // Обновляем LiveData
                _priceHistory.value = historyList.toList()

            } catch (e: Exception) {
                // Обрабатываем ошибку
                _error.value = "Ошибка загрузки: ${e.message}"
                _currentPrice.value = "—"
            } finally {
                // Снимаем состояние загрузки
                _isLoading.value = false
            }
        }
    }
}