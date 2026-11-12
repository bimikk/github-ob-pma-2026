package com.example.myapp009amynotehub

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteDao: NoteDao
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        // FAB → obrazovka pro přidání poznámky
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        // DAO
        noteDao = NoteHubDatabaseInstance.getDatabase(applicationContext).noteDao()

        // Adaptér s callbacky pro editaci a mazání
        adapter = NoteAdapter(
            onEditClick = { note ->
                val intent = Intent(this, EditNoteActivity::class.java)
                intent.putExtra(EditNoteActivity.EXTRA_NOTE_ID, note.id)
                startActivity(intent)
            },
            onDeleteClick = { note -> confirmDelete(note) }
        )

        binding.recyclerViewNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewNotes.adapter = adapter

        // --- Vyhledávání v poznámkách ---
        // Text ze SearchView držíme ve StateFlow
        val searchQuery = MutableStateFlow("")

        binding.searchViewNotes.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery.value = newText.orEmpty().trim()
                return true
            }
        })

        // Jeden collector: při změně textu se zruší předchozí dotaz (collectLatest)
        // a začne se sledovat buď celý seznam, nebo výsledky hledání.
        // Oba dotazy vrací Flow z Room → seznam se překreslí i při každé změně v DB.
        lifecycleScope.launch {
            searchQuery.collectLatest { text ->
                val flow = if (text.isEmpty()) noteDao.getAllNotes() else noteDao.searchNotes(text)
                flow.collectLatest { notes ->
                    adapter.submitList(notes)
                    binding.tvEmpty.setText(if (text.isEmpty()) R.string.empty_list else R.string.empty_search)
                    binding.tvEmpty.isVisible = notes.isEmpty()
                }
            }
        }
    }

    // Navazující úkol 15.1 – potvrzení před smazáním (dialog běží na hlavním vlákně)
    private fun confirmDelete(note: Note) {
        MaterialAlertDialogBuilder(this)
            .setTitle(note.title)
            .setMessage(R.string.delete_question)
            .setPositiveButton(R.string.yes) { _, _ -> deleteNote(note) }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun deleteNote(note: Note) {
        // samotné mazání běží na vlákně pro práci s databází
        lifecycleScope.launch(Dispatchers.IO) {
            noteDao.delete(note)
        }
    }
}
