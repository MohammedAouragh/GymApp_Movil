package es.elorrieta.gymapp.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.utils.TraductorEjercicios
import java.util.Locale

// Adapter de la lista del entrenador:
// cada fila enseña un ejercicio y tiene dos botones, Editar y Borrar.
// alEditar y alBorrar son funciones que le pasa el Fragment: el Adapter solo
// avisa de qué ejercicio se ha pulsado, y el Fragment decide qué hacer.
class GestionEjercicioAdapter(
    private var ejercicios: List<Ejercicio>,
    private val alEditar: (Ejercicio) -> Unit,
    private val alBorrar: (Ejercicio) -> Unit
) : RecyclerView.Adapter<GestionEjercicioAdapter.EjercicioHolder>() {

    class EjercicioHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtOrden: TextView = view.findViewById(R.id.txtOrden)
        val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        val txtInfo: TextView = view.findViewById(R.id.txtInfo)
        val btnEditar: ImageButton = view.findViewById(R.id.btnEditar)
        val btnBorrar: ImageButton = view.findViewById(R.id.btnBorrar)
    }

    // Crea una fila nueva a partir del XML
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gestion_ejercicio, parent, false)
        return EjercicioHolder(view)
    }

    // Rellena la fila con los datos del ejercicio de esa posicion
    override fun onBindViewHolder(holder: EjercicioHolder, position: Int) {
        val ejercicio = ejercicios[position]
        val context = holder.itemView.context

        // Numero de la serie: con getString, el numero sale con el formato del idioma
        holder.txtOrden.text = String.format(Locale.getDefault(), "%d", ejercicio.orden)

        // Nombre y tipo traducidos, igual que en la pantalla del cliente
        holder.txtNombre.text = TraductorEjercicios.traducirNombre(context, ejercicio.nombre)
        holder.txtInfo.text = context.getString(
            R.string.gestej_tipo_tiempo,
            TraductorEjercicios.traducirTipo(context, ejercicio.tipo),
            ejercicio.tiempoEstimado
        )

        // Cada boton avisa al Fragment con el ejercicio de esa fila
        holder.btnEditar.setOnClickListener { alEditar(ejercicio) }
        holder.btnBorrar.setOnClickListener { alBorrar(ejercicio) }
    }

    // Numero de filas de la lista
    override fun getItemCount(): Int {
        return ejercicios.size
    }

    // Cambia la lista y vuelve a dibujar el RecyclerView
    @SuppressLint("NotifyDataSetChanged")
    fun actualizarLista(lista: List<Ejercicio>) {
        ejercicios = lista
        notifyDataSetChanged()
    }
}