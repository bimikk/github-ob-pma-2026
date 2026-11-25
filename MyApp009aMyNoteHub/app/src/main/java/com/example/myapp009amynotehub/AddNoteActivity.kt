package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.Categories
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityAddNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNoteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        val noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        // ---------- Kategorie (Spinner) ----------
        // texty v aktuálním jazyce, do DB se ukládá klíč (Categories.keys)
        binding.spinnerCategory.adapter = spinnerAdapter(Categories.labels(this))

        // ---------- Datum vytvoření (jen informace) ----------
        val now = System.currentTimeMillis()
        binding.textCreatedAtInfo.text = getString(R.string.created_at, formatCreatedAt(now))

        // ---------- Uložení ----------
        binding.btnSaveNote.setOnClickListener {
            val title = binding.editTextTitle.text.toString().trim()
            val content = binding.editTextContent.text.toString().trim()
            val category = Categories.keys[binding.spinnerCategory.selectedItemPosition]
            val tag = normalizeTag(binding.editTextTag.text.toString())

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, R.string.fill_both, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(
                title = title,
                content = content,
                category = category,
                createdAt = now,
                tag = tag
            )

            lifecycleScope.launch {
                // zápis do DB na IO vlákně – UI se nezablokuje
                withContext(Dispatchers.IO) { noteDao.insert(note) }
                finish()
            }
        }
    }
}
