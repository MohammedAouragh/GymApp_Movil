package es.elorrieta.gymapp.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.utils.TraductorEjercicios

class EjercicioAdapter(
    private var ejercicios: List<Ejercicio>,
    private var idsCompletados: List<Long>,
    private val onEjercicioClick: (Ejercicio) -> Unit

) : RecyclerView.Adapter<EjercicioAdapter.EjercicioHolder>() {


    class EjercicioHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val nombre: TextView =
            view.findViewById(R.id.txtNombreEjercicio)

        val tipo: TextView =
            view.findViewById(R.id.txtTipoEjercicio)

        val descripcion: TextView =
            view.findViewById(R.id.txtDescripcionEjercicio)

        val tiempo: TextView =
            view.findViewById(R.id.txtTiempoEjercicio)

        val estado: TextView =
            view.findViewById(R.id.txtEstadoEjercicio)
    }



    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EjercicioHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.ejercicio_item, parent, false)

        return EjercicioHolder(view)
    }


    override fun onBindViewHolder(
        holder: EjercicioHolder,
        position: Int
    ) {

        val ejercicio = ejercicios[position]

        val context = holder.itemView.context


        holder.nombre.text = context.getString(
            R.string.ejercicios_nombre_orden,
            ejercicio.orden,
            TraductorEjercicios.traducirNombre(context, ejercicio.nombre)
        )


        holder.tipo.text =
            TraductorEjercicios.traducirTipo(context, ejercicio.tipo)


        holder.descripcion.text =
            TraductorEjercicios.traducirDescripcion(context, ejercicio.descripcion)

        holder.descripcion.visibility =
            if (ejercicio.descripcion.isNullOrBlank()) {
                View.GONE
            } else {
                View.VISIBLE
            }



        holder.tiempo.text = context.getString(
            R.string.ejercicios_tiempo,
            ejercicio.tiempoEstimado
        )


        if (idsCompletados.contains(ejercicio.id)) {

            holder.estado.text = context.getString(
                R.string.ejercicios_completado
            )

            holder.estado.setTextColor(
                context.getColor(R.color.ejercicio_tipo)
            )

        } else {

            holder.estado.text = context.getString(
                R.string.ejercicios_pendiente
            )

            holder.estado.setTextColor(
                context.getColor(R.color.ejercicio_descripcion)
            )
        }



        holder.itemView.setOnClickListener {

            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION) {

                onEjercicioClick(ejercicios[pos])
            }
        }
    }



    override fun getItemCount(): Int {

        return ejercicios.size
    }



    @SuppressLint("NotifyDataSetChanged")
    fun actualizarLista(
        lista: List<Ejercicio>,
        completados: List<Long>
    ) {

        ejercicios = lista

        idsCompletados = completados

        notifyDataSetChanged()
    }
}