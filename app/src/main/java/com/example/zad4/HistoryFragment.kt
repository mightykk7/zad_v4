package com.example.zad4

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private val historyList = mutableListOf<NumberFact>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val btnClear = view.findViewById<Button>(R.id.btnClear)
        recyclerView = view.findViewById(R.id.recyclerView)

        // Настройка RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = HistoryAdapter(requireContext(), historyList) { fact ->
            openEditScreen(fact)
        }
        recyclerView.adapter = adapter

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnClear.setOnClickListener {
            clearHistory()
        }

        loadHistory()

        return view
    }

    private fun loadHistory() {
        val history = NumberUtils.getHistory(requireContext())
        historyList.clear()
        historyList.addAll(history.reversed()) // Новые сверху
        adapter.notifyDataSetChanged()
    }

    private fun openEditScreen(fact: NumberFact) {
        val action = HistoryFragmentDirections.actionHistoryToEdit(
            factId = "${fact.number}_${fact.date}",
            number = fact.number,
            factText = fact.fact,
            date = fact.date
        )
        findNavController().navigate(action)
    }

    private fun clearHistory() {
        NumberUtils.clearHistory(requireContext())
        historyList.clear()
        adapter.notifyDataSetChanged()
        Toast.makeText(context, "История очищена", Toast.LENGTH_SHORT).show()
    }
}

// Адаптер для RecyclerView
class HistoryAdapter(
    private val context: Context,
    private val facts: List<NumberFact>,
    private val onItemClick: (NumberFact) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textNumber: TextView = view.findViewById(R.id.textNumber)
        val textFact: TextView = view.findViewById(R.id.textFact)
        val textDate: TextView = view.findViewById(R.id.textDate)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val fact = facts[position]

        holder.textNumber.text = "Число: ${fact.number}"
        holder.textFact.text = fact.fact
        holder.textDate.text = fact.date

        if (fact.isEdited) {
            holder.textFact.append(" (изменено)")
        }

        holder.btnEdit.setOnClickListener {
            onItemClick(fact)
        }

        holder.itemView.setOnClickListener {
            onItemClick(fact)
        }
    }

    override fun getItemCount() = facts.size
}