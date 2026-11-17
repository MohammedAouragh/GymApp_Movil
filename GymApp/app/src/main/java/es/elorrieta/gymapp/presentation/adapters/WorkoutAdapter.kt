package es.elorrieta.gymapp.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import es.elorrieta.gymapp.R

class WorkoutAdapter : RecyclerView.Adapter<WorkoutAdapter.WorkoutHolder>(){

    /**
     * 
     */
    class WorkoutHolder(view: View): ViewHolder(view){
        val textView: TextView

        init {
            // definir click listener aqui
            textView = view.findViewById(R.id.txt_workout)
        }
    }

    // returns a new view holder
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkoutHolder {

        val view = LayoutInflater.from(parent.context).inflate(
           R.layout.workout_item, parent, false
        )
        return TODO("Provide the return value")
    }

    override fun onBindViewHolder(
        holder: WorkoutHolder,
        position: Int
    ) {
        TODO("Not yet implemented")
    }

    override fun getItemCount(): Int {
        TODO("Not yet implemented")
    }
}

