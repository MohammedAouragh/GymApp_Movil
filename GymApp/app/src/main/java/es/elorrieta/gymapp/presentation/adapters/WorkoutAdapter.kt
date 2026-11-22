package es.elorrieta.gymapp.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.entidades.Workout
import org.w3c.dom.Text


// fuente: https://developer.android.com/develop/ui/views/layout/recyclerview
class WorkoutAdapter(private var workouts: List<Workout>) : RecyclerView.Adapter<WorkoutAdapter.WorkoutHolder>(){

    /**
     * proporciona una referencia al tipo de vista que esta utilizando
     */
    class WorkoutHolder(view: View): ViewHolder(view){
        val nombreWorkout: TextView
        val nivelWorkout: TextView
        val porcentajeEjercicios: TextView

        init {
            // definir click listener aqui
            nombreWorkout = view.findViewById(R.id.nombreWorkout)
            nivelWorkout = view.findViewById(R.id.nivelWorkout)
            porcentajeEjercicios = view.findViewById(R.id.txtEjerciciosCompletados)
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