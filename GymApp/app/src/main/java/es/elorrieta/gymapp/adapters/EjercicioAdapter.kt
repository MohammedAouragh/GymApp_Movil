package es.elorrieta.gymapp.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.entidades.Ejercicio

class EjercicioAdapter(
    private var ejercicios: List<Ejercicio>,
    private var idsCompletados: List<Long>,
    private val onEjercicioClick: (Ejercicio) -> Unit

) : RecyclerView.Adapter<EjercicioAdapter.EjercicioHolder>() {

    // ====================================
    // VIEWHOLDER
    // ====================================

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

    // ====================================
    // CREAR VISTA
    // ====================================

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EjercicioHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.ejercicio_item, parent, false)

        return EjercicioHolder(view)
    }

    // ====================================
    // MOSTRAR DATOS
    // ====================================

    override fun onBindViewHolder(
        holder: EjercicioHolder,
        position: Int
    ) {

        val ejercicio = ejercicios[position]

        val context = holder.itemView.context

        // Nombre y orden

        holder.nombre.text = context.getString(
            R.string.ejercicios_nombre_orden,
            ejercicio.orden,
            ejercicio.nombre
        )

        // Tipo

        holder.tipo.text = ejercicio.tipo

        // Descripcion opcional

        holder.descripcion.text = ejercicio.descripcion

        holder.descripcion.visibility =
            if (ejercicio.descripcion.isNullOrBlank()) {
                View.GONE
            } else {
                View.VISIBLE
            }

        // Tiempo estimado

        holder.tiempo.text = context.getString(
            R.string.ejercicios_tiempo,
            ejercicio.tiempoEstimado
        )

        // Estado del ejercicio

        if (idsCompletados.contains(ejercicio.id)) {

            holder.estado.text = context.getString(
                R.string.ejercicios_completado
            )

            holder.estado.setTextColor(
                Color.parseColor("#B6FF00")
            )

        } else {

            holder.estado.text = context.getString(
                R.string.ejercicios_pendiente
            )

            holder.estado.setTextColor(
                Color.parseColor("#AAAAAA")
            )
        }

        // Seleccionar ejercicio

        holder.itemView.setOnClickListener {

            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION) {

                onEjercicioClick(ejercicios[pos])
            }
        }
    }

    // ====================================
    // NUMERO DE ELEMENTOS
    // ====================================

    override fun getItemCount(): Int {

        return ejercicios.size
    }

    // ====================================
    // ACTUALIZAR RECYCLERVIEW
    // ====================================

    fun actualizarLista(
        lista: List<Ejercicio>,
        completados: List<Long>
    ) {

        ejercicios = lista

        idsCompletados = completados

        notifyDataSetChanged()
    }
}