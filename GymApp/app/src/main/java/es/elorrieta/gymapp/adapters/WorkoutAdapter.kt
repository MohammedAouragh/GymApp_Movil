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
import es.elorrieta.gymapp.utils.TraductorEjercicios

// fuente: https://developer.android.com/develop/ui/views/layout/recyclerview

class WorkoutAdapter(
    private var workouts: List<Workout>,
    private var porcentajes: Map<Long, Int>,
    private val onWorkoutClick: (Workout) -> Unit
) : RecyclerView.Adapter<WorkoutAdapter.WorkoutHolder>() {

    class WorkoutHolder(view: View) : ViewHolder(view) {

        val nombreWorkout: TextView =
            view.findViewById(R.id.nombreWorkout)

        val nivelWorkout: TextView =
            view.findViewById(R.id.nivelWorkout)

        val porcentajeEjercicios: TextView =
            view.findViewById(R.id.txtEjerciciosCompletados)

        val estadoWorkout: TextView =
            view.findViewById(R.id.txtEstadoWorkout)

        val btnVideo: ImageButton =
            view.findViewById(R.id.btnVideo)
    }

    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): WorkoutHolder {

        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.workout_item, viewGroup, false)

        return WorkoutHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkoutHolder,
        position: Int
    ) {

        val workout = workouts[position]
        val context = holder.itemView.context

        holder.nombreWorkout.text =
            TraductorEjercicios.traducirWorkout(
                context, workout.nombre
            )

        holder.nivelWorkout.text = context.getString(
            R.string.msg_workouts_nivel_workout,
            workout.nivel
        )

        // Mostrar el porcentaje real de ejercicios completados
        holder.porcentajeEjercicios.text = context.getString(
            R.string.msg_workouts_ejercicios_completados,
            porcentajes[workout.id] ?: 0
        )

        // Mostrar si el usuario ha completado el workout: lo está cuando ha hecho
        // todos sus ejercicios (100 %). Los colores salen de colors.xml y cambian con el tema
        if (porcentajes[workout.id] == 100) {
            holder.estadoWorkout.text = context.getString(R.string.ejercicios_completado)
            holder.estadoWorkout.setTextColor(context.getColor(R.color.ejercicio_tipo))
        } else {
            holder.estadoWorkout.text = context.getString(R.string.ejercicios_pendiente)
            holder.estadoWorkout.setTextColor(context.getColor(R.color.ejercicio_descripcion))
        }

        holder.itemView.setOnClickListener {

            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION) {
                onWorkoutClick(workouts[pos])
            }
        }

        val urlVideo: String? = workout.video

        holder.btnVideo.visibility =
            if (urlVideo.isNullOrEmpty()) View.INVISIBLE
            else View.VISIBLE

        if (!urlVideo.isNullOrEmpty()) {

            holder.btnVideo.setOnClickListener {

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    urlVideo.toUri()
                )

                val chooser = Intent.createChooser(
                    intent,
                    context.getString(R.string.abrir_con)
                )

                context.startActivity(chooser)
            }
        }
    }

    override fun getItemCount(): Int {
        return workouts.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun actualizarLista(lista: List<Workout>) {
        workouts = lista
        notifyDataSetChanged()
    }
}