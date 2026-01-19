package com.example.zad4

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
import androidx.navigation.fragment.navArgs

class EditFactFragment : Fragment() {

    private val args: EditFactFragmentArgs by navArgs()
    private lateinit var editNumber: EditText
    private lateinit var editFact: EditText
    private lateinit var textDate: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_edit_fact, container, false)

        editNumber = view.findViewById(R.id.editNumber)
        editFact = view.findViewById(R.id.editFact)
        textDate = view.findViewById(R.id.textDate)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        // Заполняем поля данными
        editNumber.setText(args.number.toString())
        editFact.setText(args.factText)
        textDate.text = "Дата: ${args.date}"

        btnSave.setOnClickListener {
            saveChanges()
        }

        btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }

        btnDelete.setOnClickListener {
            deleteFact()
        }

        return view
    }

    private fun saveChanges() {
        val newNumber = editNumber.text.toString().toIntOrNull()
        val newFact = editFact.text.toString().trim()

        if (newNumber == null) {
            Toast.makeText(context, "Введите корректное число", Toast.LENGTH_SHORT).show()
            return
        }

        if (newFact.isEmpty()) {
            Toast.makeText(context, "Введите факт", Toast.LENGTH_SHORT).show()
            return
        }

        val oldFact = NumberFact(
            number = args.number,
            fact = args.factText,
            date = args.date
        )

        val updatedFact = NumberFact(
            number = newNumber,
            fact = newFact,
            date = args.date,
            isEdited = true
        )

        // Обновляем в истории
        NumberUtils.updateFactInHistory(requireContext(), oldFact, updatedFact)

        Toast.makeText(context, "Факт обновлен!", Toast.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }

    private fun deleteFact() {
        val factToDelete = NumberFact(
            number = args.number,
            fact = args.factText,
            date = args.date
        )

        val history = NumberUtils.getHistory(requireContext())
        history.removeAll {
            it.number == factToDelete.number &&
                    it.date == factToDelete.date &&
                    it.fact == factToDelete.fact
        }

        val prefs = requireContext().getSharedPreferences("number_facts_prefs", android.content.Context.MODE_PRIVATE)
        val gson = com.google.gson.Gson()
        val json = gson.toJson(history)
        prefs.edit().putString("history", json).apply()

        Toast.makeText(context, "Факт удален", Toast.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }
}