package es.elorrieta.gymapp.presentation.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.presentation.adapters.WorkoutAdapter

class WorkoutsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_workouts)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val dataSet = arrayOf("enero", "febreri", "marci")
        val workoutAdpt = WorkoutAdapter(dataSet)

        val reciclado: RecyclerView = findViewById(R.id.miReciclado)
        reciclado.layoutManager = LinearLayoutManager(this)
        reciclado.adapter = workoutAdpt
    }
}