// TodoAdapter.kt
package com.amel.tugasbahasainggris

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class TodoAdapter(
    private var items: List<TodoItem>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit,
    private val onToggleComplete: (Int) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    class TodoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: CardView = view.findViewById(R.id.cardView)
        val checkBox: CheckBox = view.findViewById(R.id.checkBoxComplete)
        val title: TextView = view.findViewById(R.id.textTitle)
        val description: TextView = view.findViewById(R.id.textDescription)
        val dateTime: TextView = view.findViewById(R.id.textDateTime)
        val priority: TextView = view.findViewById(R.id.textPriority)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_todo, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.title
        holder.description.text = item.description
        holder.checkBox.isChecked = item.isCompleted

        val dateTimeText = buildString {
            if (item.date.isNotEmpty()) append("📅 ${item.date}")
            if (item.time.isNotEmpty()) {
                if (item.date.isNotEmpty()) append("  ")
                append("🕐 ${item.time}")
            }
        }
        holder.dateTime.text = dateTimeText
        holder.dateTime.visibility = if (dateTimeText.isEmpty()) View.GONE else View.VISIBLE

        holder.description.visibility = if (item.description.isEmpty()) View.GONE else View.VISIBLE

        holder.priority.text = item.priority
        val priorityColor = when (item.priority) {
            "Tinggi" -> 0xFFFF5252.toInt()
            "Sedang" -> 0xFFFFAB40.toInt()
            else -> 0xFF69F0AE.toInt()
        }
        holder.priority.setBackgroundColor(priorityColor)

        if (item.isCompleted) {
            holder.title.paintFlags = holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.cardView.alpha = 0.6f
        } else {
            holder.title.paintFlags = holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.cardView.alpha = 1.0f
        }

        holder.checkBox.setOnClickListener { onToggleComplete(position) }
        holder.btnEdit.setOnClickListener { onEdit(position) }
        holder.btnDelete.setOnClickListener { onDelete(position) }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<TodoItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
