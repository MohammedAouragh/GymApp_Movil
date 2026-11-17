package es.elorrieta.gymapp.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R

class WorkoutAdapter : RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkoutViewHolder {
        TODO("Not yet implemented")

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout, parent, false)

        return WorkoutViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkoutViewHolder,
        position: Int
    ) {
        TODO("Not yet implemented")
    }

    override fun getItemCount(): Int {
        TODO("Not yet implemented")
    }

    class WorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val nombre = itemView.findViewById<TextView>(R.id.wdNombre)
    }

}

