package com.example.myapp010asharedtasklist

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp010asharedtasklist.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TaskAdapter
    private var listener: ListenerRegistration? = null

    // Kolekce ve Firestore – všechna zařízení s aplikací sdílí stejný seznam
    private val collectionName = "tasks_2026"

    // Předchozí stav seznamu – pro detekci změn (notifikace)
    private var previousTasks: List<Task> = emptyList()
    private var firstSnapshot = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left + 16.dp, bars.top + 16.dp, bars.right + 16.dp, bars.bottom + 16.dp)
            insets
        }

        db = Firebase.firestore

        // Notifikace (část 7)
        createNotificationChannel()
        requestNotificationPermission()

        // Adapter + RecyclerView
        adapter = TaskAdapter(
            tasks = emptyList(),
            onChecked = { task -> toggleCompleted(task) },
            onDelete = { task -> deleteTask(task) }
        )
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewTasks.adapter = adapter

        // CREATE – přidání úkolu
        binding.buttonAdd.setOnClickListener {
            val title = binding.inputTask.text.toString().trim()
            if (title.isNotEmpty()) {
                addTask(title)
                binding.inputTask.text.clear()
            } else {
                Toast.makeText(this, R.string.empty_title, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // READ – realtime posluchač běží jen když je aktivita vidět
    override fun onStart() {
        super.onStart()
        listenForTasks()
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
        listener = null
    }

    // ---------------- CRUD nad Firestore ----------------

    private fun addTask(title: String) {
        val task = Task(
            title = title,
            completed = false,
            createdAt = System.currentTimeMillis(),
            author = Build.MODEL
        )
        // add() → Firestore vygeneruje náhodné 20znakové ID dokumentu
        db.collection(collectionName).add(task)
            .addOnFailureListener { showError(it) }
    }

    // UPDATE – místo hledání podle title (whereEqualTo) použijeme přímo ID dokumentu.
    // Je to rychlejší a funguje i u dvou úkolů se stejným názvem.
    private fun toggleCompleted(task: Task) {
        db.collection(collectionName).document(task.id)
            .update("completed", !task.completed)
            .addOnFailureListener { showError(it) }
    }

    // DELETE
    private fun deleteTask(task: Task) {
        db.collection(collectionName).document(task.id)
            .delete()
            .addOnFailureListener { showError(it) }
    }

    private fun listenForTasks() {
        listener = db.collection(collectionName)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            // sleduje kolekci v reálném čase – změna z jiného zařízení přijde sama
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    showError(error)
                    return@addSnapshotListener
                }
                // převede dokumenty na seznam objektů Task (včetně @DocumentId)
                val taskList = snapshots?.toObjects(Task::class.java) ?: emptyList()

                // porovná starý a nový seznam → notifikace (při prvním načtení ne)
                if (!firstSnapshot) detectChanges(previousTasks, taskList)
                firstSnapshot = false
                previousTasks = taskList

                adapter.submitList(taskList)
                binding.textEmpty.isVisible = taskList.isEmpty()
                val done = taskList.count { it.completed }
                binding.textSummary.text = getString(R.string.summary, done, taskList.size)
            }
    }

    // ---------------- Notifikace (část 7) ----------------

    private fun createNotificationChannel() {
        // NotificationChannel existuje až od Androidu 8 (API 26)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        // od Androidu 13 (API 33) se musí o notifikace požádat
        if (Build.VERSION.SDK_INT >= 33 &&
            ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001
            )
        }
    }

    private fun showNotification(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return // bez povolení notifikaci nezobrazíme

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_task_done_24)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(System.currentTimeMillis().toInt(), notification)
    }

    // Porovná starý a nový seznam: nově dokončený úkol a nový úkol → notifikace
    private fun detectChanges(oldList: List<Task>, newList: List<Task>) {
        val oldById = oldList.associateBy { it.id }
        newList.forEach { newTask ->
            val oldTask = oldById[newTask.id]
            when {
                oldTask == null -> showNotification(
                    getString(R.string.notif_new_title),
                    getString(R.string.notif_new_text, newTask.title, newTask.author)
                )
                !oldTask.completed && newTask.completed -> showNotification(
                    getString(R.string.notif_done_title),
                    getString(R.string.notif_done_text, newTask.title)
                )
            }
        }
    }

    private fun showError(e: Exception) {
        Log.e("SharedTaskList", "Firestore chyba", e)
        Toast.makeText(this, getString(R.string.error, e.localizedMessage), Toast.LENGTH_LONG).show()
    }

    private val Int.dp: Int get() = (this * resources.displayMetrics.density).toInt()

    companion object {
        private const val CHANNEL_ID = "tasks_channel"
    }
}
