package com.example.myapp009amynotehub

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.databinding.ItemNoteBinding

/**
 * Adaptér propojuje seznam poznámek s RecyclerView.
 * Mazání ani editaci sám neřeší – kliknutí jen předá do MainActivity přes callbacky.
 */
class NoteAdapter(
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    private var notes: List<Note> = emptyList()

    class NoteViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        val context = holder.itemView.context

        holder.binding.tvNoteId.text = context.getString(R.string.note_id_short, note.id)
        holder.binding.tvNoteTitle.text = note.title
        holder.binding.tvNoteContent.text = note.content

        // verze 2 – zobrazení kategorie a data vytvoření
        holder.binding.tvNoteCategory.text = note.category
        holder.binding.tvNoteDate.text = context.formatCreatedAt(note.createdAt)

        holder.binding.ivEdit.setOnClickListener { onEditClick(note) }
        holder.binding.ivDelete.setOnClickListener { onDeleteClick(note) }
        holder.binding.root.setOnClickListener { onEditClick(note) }
    }

    override fun getItemCount(): Int = notes.size

    fun submitList(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}
