package com.amel.tugasbahasainggris

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TodoAdapter
    private lateinit var addButton: ImageButton
    private val todoList = mutableListOf<TodoItem>()
    private lateinit var emptyView: LinearLayout
    private lateinit var filterSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerViewTodos)
        addButton = findViewById(R.id.buttonAdd)
        emptyView = findViewById(R.id.emptyView)
        filterSpinner = findViewById(R.id.filterSpinner)

        setupRecyclerView()
        setupFilterSpinner()
        updateEmptyView()

        addButton.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = TodoAdapter(todoList,
            onEdit = { position -> showEditTaskDialog(position) },
            onDelete = { position -> deleteTask(position) },
            onToggleComplete = { position -> toggleComplete(position) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                deleteTask(vh.adapterPosition)
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    private fun setupFilterSpinner() {
        val filters = arrayOf("Semua Tugas", "Aktif", "Selesai", "Prioritas Tinggi")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, filters)
        filterSpinner.adapter = spinnerAdapter

        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterTasks(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filterTasks(filterType: Int) {
        val filtered = when (filterType) {
            1 -> todoList.filter { !it.isCompleted }
            2 -> todoList.filter { it.isCompleted }
            3 -> todoList.filter { it.priority == "Tinggi" }
            else -> todoList
        }
        adapter.updateList(filtered)
        updateEmptyView()
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val editTitle = dialogView.findViewById<EditText>(R.id.editTaskTitle)
        val editDesc = dialogView.findViewById<EditText>(R.id.editTaskDescription)
        val btnDate = dialogView.findViewById<Button>(R.id.btnSelectDate)
        val btnTime = dialogView.findViewById<Button>(R.id.btnSelectTime)
        val spinnerPriority = dialogView.findViewById<Spinner>(R.id.spinnerPriority)

        var selectedDate = ""
        var selectedTime = ""

        val priorities = arrayOf("Rendah", "Sedang", "Tinggi")
        spinnerPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priorities)

        btnDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                selectedDate = String.format("%02d/%02d/%d", day, month + 1, year)
                btnDate.text = selectedDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                selectedTime = String.format("%02d:%02d", hour, minute)
                btnTime.text = selectedTime
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Tambah Tugas Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val title = editTitle.text.toString()
                val desc = editDesc.text.toString()
                if (title.isNotEmpty()) {
                    val task = TodoItem(
                        title = title,
                        description = desc,
                        date = selectedDate,
                        time = selectedTime,
                        priority = spinnerPriority.selectedItem.toString(),
                        createdAt = System.currentTimeMillis()
                    )
                    todoList.add(0, task)
                    adapter.notifyItemInserted(0)
                    recyclerView.scrollToPosition(0)
                    updateEmptyView()
                    Toast.makeText(this, "Tugas ditambahkan", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditTaskDialog(position: Int) {
        val task = todoList[position]
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val editTitle = dialogView.findViewById<EditText>(R.id.editTaskTitle)
        val editDesc = dialogView.findViewById<EditText>(R.id.editTaskDescription)
        val btnDate = dialogView.findViewById<Button>(R.id.btnSelectDate)
        val btnTime = dialogView.findViewById<Button>(R.id.btnSelectTime)
        val spinnerPriority = dialogView.findViewById<Spinner>(R.id.spinnerPriority)

        editTitle.setText(task.title)
        editDesc.setText(task.description)
        btnDate.text = task.date.ifEmpty { "Pilih Tanggal" }
        btnTime.text = task.time.ifEmpty { "Pilih Waktu" }

        var selectedDate = task.date
        var selectedTime = task.time

        val priorities = arrayOf("Rendah", "Sedang", "Tinggi")
        spinnerPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priorities)
        spinnerPriority.setSelection(priorities.indexOf(task.priority))

        btnDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                selectedDate = String.format("%02d/%02d/%d", day, month + 1, year)
                btnDate.text = selectedDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                selectedTime = String.format("%02d:%02d", hour, minute)
                btnTime.text = selectedTime
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Tugas")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                todoList[position] = task.copy(
                    title = editTitle.text.toString(),
                    description = editDesc.text.toString(),
                    date = selectedDate,
                    time = selectedTime,
                    priority = spinnerPriority.selectedItem.toString()
                )
                adapter.notifyItemChanged(position)
                Toast.makeText(this, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteTask(position: Int) {
        if (position >= 0 && position < todoList.size) {
            todoList.removeAt(position)
            adapter.notifyItemRemoved(position)
            updateEmptyView()
            Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleComplete(position: Int) {
        todoList[position] = todoList[position].copy(isCompleted = !todoList[position].isCompleted)
        adapter.notifyItemChanged(position)
    }

    private fun updateEmptyView() {
        if (todoList.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
        }
    }
}