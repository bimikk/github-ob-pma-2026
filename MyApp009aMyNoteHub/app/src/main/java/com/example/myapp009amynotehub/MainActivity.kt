package com.example.myapp009amynotehub

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp009amynotehub.data.Categories
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteDao: NoteDao
    private lateinit var adapter: NoteAdapter

    // Stav filtrů – při každé změně se znovu spustí dotaz do DB
    private val searchQuery = MutableStateFlow("")
    private val categoryFilter = MutableStateFlow<String?>(null) // null = všechny kategorie
    private val tagFilter = MutableStateFlow<String?>(null)      // null = všechny štítky

    private lateinit var tagFilterAdapter: ArrayAdapter<String>
    private var tags: List<String> = emptyList()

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

        // Dvojjazyčnost – tlačítko ukazuje jazyk, na který se přepne
        binding.btnLanguage.setText(
            if (AppLanguage.current() == "cs") R.string.switch_to_en else R.string.switch_to_cs
        )
        binding.btnLanguage.setOnClickListener { AppLanguage.toggle() }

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

        setupSearch()
        setupCategoryFilter()
        setupTagFilter()

        // Jeden collector pro všechno: hledaný text + kategorie + štítek.
        // combine() spojí tři StateFlow, collectLatest zruší předchozí dotaz
        // a Flow z Room překreslí seznam i při každé změně v databázi.
        lifecycleScope.launch {
            combine(searchQuery, categoryFilter, tagFilter) { text, category, tag ->
                Triple(text, category, tag)
            }.collectLatest { (text, category, tag) ->
                noteDao.filterNotes(text, category, tag).collect { notes ->
                    adapter.submitList(notes)
                    val filtering = text.isNotEmpty() || category != null || tag != null
                    binding.tvEmpty.setText(if (filtering) R.string.empty_search else R.string.empty_list)
                    binding.tvEmpty.isVisible = notes.isEmpty()
                }
            }
        }
    }

    // --- Vyhledávání v názvu a obsahu (verze 2) ---
    private fun setupSearch() {
        binding.searchViewNotes.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery.value = newText.orEmpty().trim()
                return true
            }
        })
    }

    // --- Filtr podle kategorie (verze 3) ---
    private fun setupCategoryFilter() {
        val items = listOf(getString(R.string.filter_all_categories)) + Categories.labels(this)
        binding.spinnerFilterCategory.adapter = spinnerAdapter(items)
        binding.spinnerFilterCategory.onItemSelected { position ->
            categoryFilter.value = if (position == 0) null else Categories.keys[position - 1]
        }
    }

    // --- Filtr podle štítku (verze 3) – nabídka se plní ze štítků uložených v DB ---
    private fun setupTagFilter() {
        tagFilterAdapter = spinnerAdapter(listOf(getString(R.string.filter_all_tags)))
        binding.spinnerFilterTag.adapter = tagFilterAdapter
        binding.spinnerFilterTag.onItemSelected { position ->
            tagFilter.value = if (position == 0) null else tags.getOrNull(position - 1)
        }

        lifecycleScope.launch {
            noteDao.getAllTags().collect { newTags ->
                val selected = tagFilter.value
                tags = newTags
                tagFilterAdapter.clear()
                tagFilterAdapter.add(getString(R.string.filter_all_tags))
                tagFilterAdapter.addAll(newTags.map { getString(R.string.tag_format, it) })
                tagFilterAdapter.notifyDataSetChanged()

                // zachovat vybraný štítek, pokud v DB pořád existuje
                val index = if (selected == null) -1 else newTags.indexOf(selected)
                binding.spinnerFilterTag.setSelection(index + 1, false)
                if (index == -1) tagFilter.value = null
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
