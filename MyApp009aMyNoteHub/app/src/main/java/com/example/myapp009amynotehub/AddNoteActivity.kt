package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.ArrayAdapter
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
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Categories.all)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = categoryAdapter

        // ---------- Datum vytvoření (jen informace) ----------
        val now = System.currentTimeMillis()
        binding.textCreatedAtInfo.text = getString(R.string.created_at, formatCreatedAt(now))

        // ---------- Uložení ----------
        binding.btnSaveNote.setOnClickListener {
            val title = binding.editTextTitle.text.toString().trim()
            val content = binding.editTextContent.text.toString().trim()
            val category = binding.spinnerCategory.selectedItem.toString()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, R.string.fill_both, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(title = title, content = content, category = category, createdAt = now)

            lifecycleScope.launch {
                // zápis do DB na IO vlákně – UI se nezablokuje
                withContext(Dispatchers.IO) { noteDao.insert(note) }
                finish()
            }
        }
    }
}
