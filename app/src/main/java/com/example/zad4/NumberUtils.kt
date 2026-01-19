package com.example.zad4

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

object NumberUtils {
    private const val PREFS = "number_facts_prefs"
    private const val KEY_LAST = "last_fact"
    private const val KEY_HISTORY = "history"

    fun saveLastFact(context: Context, fact: NumberFact) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val factWithDate = fact.copy(date = dateFormat.format(Date()))

        val json = Gson().toJson(factWithDate)
        prefs.edit().putString(KEY_LAST, json).apply()

        // Также добавляем в историю
        addToHistory(context, factWithDate)
    }

    fun getLastFact(context: Context): NumberFact? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_LAST, null)
        return if (!json.isNullOrEmpty()) {
            Gson().fromJson(json, NumberFact::class.java)
        } else {
            null
        }
    }

    fun addToHistory(context: Context, fact: NumberFact) {
        val history = getHistory(context)
        history.add(fact)

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = Gson().toJson(history)
        prefs.edit().putString(KEY_HISTORY, json).apply()
    }

    fun getHistory(context: Context): MutableList<NumberFact> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_HISTORY, "[]")
        return Gson().fromJson(json, object : TypeToken<MutableList<NumberFact>>() {}.type)
            ?: mutableListOf()
    }

    fun updateFactInHistory(context: Context, oldFact: NumberFact, newFact: NumberFact) {
        val history = getHistory(context)
        val index = history.indexOfFirst {
            it.number == oldFact.number && it.date == oldFact.date
        }
        if (index != -1) {
            history[index] = newFact.copy(
                date = oldFact.date,
                isEdited = true
            )
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val json = Gson().toJson(history)
            prefs.edit().putString(KEY_HISTORY, json).apply()
        }
    }

    fun clearHistory(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_HISTORY).remove(KEY_LAST).apply()
    }
}