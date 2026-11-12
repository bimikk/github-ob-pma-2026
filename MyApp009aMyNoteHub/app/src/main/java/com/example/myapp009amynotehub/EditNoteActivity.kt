package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.Categories
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityEditNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditNoteActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
    }

    private lateinit var binding: ActivityEditNoteBinding
    private lateinit var noteDao: NoteDao
    private var note: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        // Kategorie – stejný Spinner jako při přidání
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Categories.all)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = categoryAdapter

        // ID poznámky z Intentu (navazující úkol 15.2 – zobrazení ID)
        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, -1)
        binding.tvNoteId.text = getString(R.string.note_id_label, noteId)

        // Načtení poznámky z DB podle ID a naplnění polí
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) { noteDao.getNoteById(noteId) }
            if (loaded == null) {
                finish()
                return@launch
            }
            note = loaded
            binding.etEditTitle.setText(loaded.title)
            binding.etEditContent.setText(loaded.content)
            binding.spinnerCategory.setSelection(Categories.all.indexOf(loaded.category).coerceAtLeast(0))
            binding.textCreatedAtInfo.text = getString(R.string.created_at, formatCreatedAt(loaded.createdAt))
        }

        binding.btnSaveChanges.setOnClickListener {
            val original = note ?: return@setOnClickListener
            val title = binding.etEditTitle.text.toString().trim()
            val content = binding.etEditContent.text.toString().trim()
            val category = binding.spinnerCategory.selectedItem.toString()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, R.string.fill_both, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // copy() zachová ID i datum vytvoření → Room aktualizuje správný řádek
            val updated = original.copy(title = title, content = content, category = category)

            lifecycleScope.launch {
                withContext(Dispatchers.IO) { noteDao.update(updated) }
                finish()
            }
        }
    }
}
