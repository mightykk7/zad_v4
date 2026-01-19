package com.example.zad4

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class MainFragment : Fragment() {
    private lateinit var editNumber: EditText
    private lateinit var textFact: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_main, container, false)

        editNumber = view.findViewById(R.id.editNumber)
        textFact = view.findViewById(R.id.textFact)
        val btnGetFact = view.findViewById<Button>(R.id.btnGetFact)
        val btnGoToHistory = view.findViewById<Button>(R.id.btnGoToHistory)

        btnGetFact.setOnClickListener {
            val input = editNumber.text.toString().trim()
            if (input.isEmpty()) {
                Toast.makeText(context, "Введите число", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val number = input.toIntOrNull()
            if (number == null) {
                Toast.makeText(context, "Введите корректное число", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (number < 0) {
                Toast.makeText(context, "Введите положительное число", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loadFact(number)
        }

        btnGoToHistory.setOnClickListener {
            // Переход ко второму фрагменту
            findNavController().navigate(R.id.action_main_to_history)
        }

        return view
    }

    private fun loadFact(number: Int) {
        // Показываем загрузку
        textFact.text = "Загружаем факт о числе $number..."

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Используем HTTPS
                val fact = getFactFromApi(number)
                withContext(Dispatchers.Main) {
                    textFact.text = fact
                    saveFact(number, fact)
                    Toast.makeText(context, "Факт сохранён!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // Если ошибка, показываем мок-данные
                    val mockFact = getMockFact(number)
                    textFact.text = "$mockFact"
                    saveFact(number, mockFact)
                }
            }
        }
    }

    private suspend fun getFactFromApi(number: Int): String {
        return withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                // ВАЖНО: HTTPS вместо HTTP
                val url = URL("https://numbersapi.com/$number")
                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // Читаем ответ
                    val inputStream = connection.inputStream
                    val text = inputStream.bufferedReader().use { it.readText() }
                    inputStream.close()
                    text
                } else {
                    throw Exception("Ошибка сервера: $responseCode")
                }
            } catch (e: Exception) {
                // Если API не работает, возвращаем локальные-данные
                getMockFact(number)
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun getMockFact(number: Int): String {
        val facts = listOf(
            "$number - интересное число! (локальные-данные)",
            "Факт о $number: это натуральное число",
            "$number используется в математике",
            "Про $number много интересного",
            "$number - простое/составное число",
            "В двоичной системе $number = ${Integer.toBinaryString(number)}",
            "В шестнадцатеричной системе $number = ${Integer.toHexString(number)}"
        )
        return facts.random()
    }

    private fun saveFact(number: Int, fact: String) {
        try {
            // Используем NumberUtils вместо SharedPreferences напрямую
            val numberFact = NumberFact(
                number = number,
                fact = fact
            )
            NumberUtils.saveLastFact(requireContext(), numberFact)
        } catch (e: Exception) {
            // Игнорируем ошибки сохранения
        }
    }
}