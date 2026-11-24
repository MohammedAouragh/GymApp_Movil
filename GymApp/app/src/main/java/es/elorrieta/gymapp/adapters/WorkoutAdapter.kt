package es.elorrieta.gymapp.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.entidades.Workout
import java.net.URI


// fuente: https://developer.android.com/develop/ui/views/layout/recyclerview
class WorkoutAdapter(private var workouts: List<Workout> ,
                     private val onWorkoutClick: (Workout) -> Unit) : RecyclerView.Adapter<WorkoutAdapter.WorkoutHolder>(){

    /**
     * proporciona una referencia al tipo de vista que esta utilizando
     */
    class WorkoutHolder(view: View): ViewHolder(view){
        val nombreWorkout: TextView
        val nivelWorkout: TextView
        val porcentajeEjercicios: TextView
       val btnVideo: ImageButton

        init {
            // definir click listener aqui
            nombreWorkout = view.findViewById(R.id.nombreWorkout)
            nivelWorkout = view.findViewById(R.id.nivelWorkout)
            porcentajeEjercicios = view.findViewById(R.id.txtEjerciciosCompletados)
            btnVideo = view.findViewById<ImageButton>(R.id.btnVideo)
        }
    }

    /**
     * Crear nueva vista
     * (invocado por el layout manager)
     */
    override fun onCreateViewHolder( viewGroup: ViewGroup, viewType: Int): WorkoutHolder {
        // crea una nueva vista, que define el UI del item de la lista
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.workout_item, viewGroup, false)

        return WorkoutHolder(view)
    }

    /**
     * reemplaza el contenido de una vista
     * (invocado por el layout manager)
     */
    override fun onBindViewHolder( holder: WorkoutHolder, position: Int ) {

        // obtiene el elemento de tus datos en esta posicion
        // y reemplaza el contenido de la vista con este elemento
        holder.nombreWorkout.text = workouts.get(position).nombre
        holder.nivelWorkout.text = holder.itemView.context
            .getString(R.string.msg_workouts_nivel_workout, workouts.get(position).nivel)
        holder.porcentajeEjercicios.text = holder.itemView.context
            .getString(R.string.msg_workouts_ejercicios_completados, 55)

        holder.itemView.setOnClickListener {

            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION) {
                onWorkoutClick(workouts[pos])
            }
        }

        val urlVideo: String? = workouts.get(position).video

        holder.btnVideo.visibility = if (urlVideo.isNullOrEmpty()) View.INVISIBLE else View.VISIBLE

        if (!urlVideo.isNullOrEmpty()){
            holder.btnVideo.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlVideo))
                val chooser = Intent.createChooser(intent, "open with.,,,")
                holder.itemView.context.startActivity(chooser)
            }
        }
    }

    // retorna la cantidad de tu conjunto de datos
    //(invocado por el layout manager)
    override fun getItemCount(): Int {
        return workouts.size
    }

    fun actualizarLista(lista: List<Workout>){
        workouts =  lista
        notifyDataSetChanged()
    }
}