package com.example.counter

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class PriceRepository {

    private val TAG = "PriceRepository"

    /**
     * Получает текущую цену криптовалюты через CryptoCompare API
     * @param crypto - символ криптовалюты (BTC, ETH и т.д.)
     * @param fiat - символ фиатной валюты (USD, EUR и т.д.)
     * @return Double - цена
     * @throws Exception при ошибках
     */
    suspend fun getPrice(crypto: String, fiat: String): Double {
        return withContext(Dispatchers.IO) {
            // Формируем URL для CryptoCompare
            val urlString = "https://min-api.cryptocompare.com/data/price?fsym=$crypto&tsyms=$fiat"
            Log.d(TAG, "Запрос к API: $urlString")

            var connection: HttpURLConnection? = null

            try {
                val url = URL(urlString)
                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "CryptoWatch-Android-App")

                val responseCode = connection.responseCode
                Log.d(TAG, "Код ответа: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = reader.readText()  // упрощённое чтение
                    reader.close()

                    Log.d(TAG, "Ответ API: $response")

                    // Парсим JSON: {"USD": 62345.21}
                    val jsonObject = JSONObject(response)

                    if (!jsonObject.has(fiat)) {
                        throw Exception("Валюта $fiat не найдена в ответе. Попробуйте другую (USD/EUR/RUB).")
                    }

                    val price = jsonObject.getDouble(fiat)
                    Log.d(TAG, "Получена цена: $price $fiat за 1 $crypto")
                    price
                } else {
                    val error = connection.errorStream?.let {
                        BufferedReader(InputStreamReader(it)).readText()
                    } ?: "Неизвестная ошибка"
                    Log.e(TAG, "Ошибка API ($responseCode): $error")
                    throw Exception("HTTP $responseCode: $error")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка получения котировки", e)
                throw Exception("Не удалось получить котировку: ${e.message ?: e::class.simpleName}")
            } finally {
                connection?.disconnect()
            }
        }
    }
}