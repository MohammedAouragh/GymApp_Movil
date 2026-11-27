package es.elorrieta.gymapp.adapters

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.entidades.Workout


// fuente: https://developer.android.com/develop/ui/views/layout/recyclerview
class WorkoutAdapter(private var workouts: List<Workout> ,
                     private val onWorkoutClick: (Workout) -> Unit) : RecyclerView.Adapter<WorkoutAdapter.WorkoutHolder>(){

    class WorkoutHolder(view: View): ViewHolder(view){
        val nombreWorkout: TextView = view.findViewById(R.id.nombreWorkout)
        val nivelWorkout: TextView = view.findViewById(R.id.nivelWorkout)
        val porcentajeEjercicios: TextView = view.findViewById(R.id.txtEjerciciosCompletados)
        val btnVideo: ImageButton = view.findViewById<ImageButton>(R.id.btnVideo)
    }


    override fun onCreateViewHolder( viewGroup: ViewGroup, viewType: Int): WorkoutHolder {
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.workout_item, viewGroup, false)

        return WorkoutHolder(view)
    }


    override fun onBindViewHolder( holder: WorkoutHolder, position: Int ) {

        holder.nombreWorkout.text = workouts[position].nombre
        holder.nivelWorkout.text = holder.itemView.context
            .getString(R.string.msg_workouts_nivel_workout, workouts[position].nivel)
        holder.porcentajeEjercicios.text = holder.itemView.context
            .getString(R.string.msg_workouts_ejercicios_completados, 55)

        holder.itemView.setOnClickListener {

            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION) {
                onWorkoutClick(workouts[pos])
            }
        }

        val urlVideo: String? = workouts[position].video

        holder.btnVideo.visibility = if (urlVideo.isNullOrEmpty()) View.INVISIBLE else View.VISIBLE

        if (!urlVideo.isNullOrEmpty()){
            holder.btnVideo.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, urlVideo.toUri())
                val chooser = Intent.createChooser(intent, "open with.,,,")
                holder.itemView.context.startActivity(chooser)
            }
        }
    }

    override fun getItemCount(): Int {
        return workouts.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun actualizarLista(lista: List<Workout>){
        workouts =  lista
        notifyDataSetChanged()
    }
}