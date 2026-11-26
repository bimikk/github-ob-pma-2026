package com.example.myapp010asharedtasklist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp010asharedtasklist.databinding.ItemTaskBinding

// Adapter obsluhuje zobrazení seznamu úkolů v RecyclerView.
// Přijímá list úkolů a callbacky pro změnu stavu a smazání.
class TaskAdapter(
    private var tasks: List<Task>,
    private val onChecked: (Task) -> Unit, // zavolá se při kliknutí na checkbox
    private val onDelete: (Task) -> Unit   // zavolá se při kliknutí na ikonu smazání
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    // ViewHolder drží jeden řádek seznamu (item_task.xml) a jeho view binding.
    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val b = holder.binding

        b.textTitle.text = task.title
        b.textAuthor.text = b.root.context.getString(R.string.added_from, task.author.ifEmpty { "?" })

        // splněný úkol přeškrtneme a zesvětlíme
        b.textTitle.paintFlags = if (task.completed) {
            b.textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            b.textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        b.textTitle.alpha = if (task.completed) 0.5f else 1f

        // 1. odpojit starý listener, aby se nespustil při programové změně
        b.checkCompleted.setOnCheckedChangeListener(null)
        // 2. nastavit stav podle dat
        b.checkCompleted.isChecked = task.completed
        // 3. připojit listener pro změnu uživatelem
        b.checkCompleted.setOnCheckedChangeListener { _, _ -> onChecked(task) }

        b.imageDelete.setOnClickListener { onDelete(task) }
    }

    override fun getItemCount() = tasks.size

    // Aktualizace seznamu – nahradí starý list novým a překreslí RecyclerView
    fun submitList(newList: List<Task>) {
        tasks = newList
        notifyDataSetChanged()
    }
}
