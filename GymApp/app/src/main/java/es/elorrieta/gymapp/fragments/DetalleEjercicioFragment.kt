package es.elorrieta.gymapp.fragments

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.bd.entidades.EjercicioCompletado
import es.elorrieta.gymapp.bd.entidades.Usuario
import es.elorrieta.gymapp.bd.entidades.WorkoutCompletado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [DetalleEjercicioFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class DetalleEjercicioFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var db: GymDatabase
    private var usuarioId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val  view = inflater.inflate(R.layout.fragment_detalle_ejercicio, container, false)
        db = GymDatabase(requireContext())


        val idEjer: Number? = arguments?.getLong("ejercicioId")

        // Obtener el usuario actual
        val prefs = requireContext().getSharedPreferences(
            "gymapp_prefs",
            Context.MODE_PRIVATE
        )

        usuarioId = prefs.getLong("usuarioId", -1L)

        // Comprobar los identificadores
        if (usuarioId == -1L) {

            Toast.makeText(
                requireContext(),
                R.string.ejercicio_detalles_error,
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
        } else{
            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO){
                // obtener el eejer por id
                val ejercicio: Ejercicio? = db.getEjercicioDao().getById(idEjer as Long)
                val usuario: Usuario? = db.getUsuarioDao().getById(usuarioId)


                if (ejercicio != null && usuario != null) {
                   // nivel user
                    view.findViewById<TextView>(R.id.txt_nivel_usuario).text = getString(R.string.msg_frg_ejercicio_nivel_usuario,
                        usuario.nivel)

                    // datos ejercicio
                    view.findViewById<TextView>(R.id.txt_nombre_ejercicio).text = ejercicio.nombre
                    view.findViewById<TextView>(R.id.txt_descripcion_ejercicio).text = ejercicio.descripcion
                    view.findViewById<TextView>(R.id.txt_tipo_ejercicio).text = ejercicio.tipo
                    view.findViewById<TextView>(R.id.txt_tiempo_estimado_ejercicio).text = getString(R.string.val_frg_ejercicio_tiempo_estimado,
                        ejercicio.tiempoEstimado)

                    val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id, ejercicio.id) == 1
                    view.findViewById<TextView>(R.id.txtEstadoEjercicio).text = completado.toString()
                    view.findViewById<CheckBox>(R.id.cbxCompletado).isChecked = completado

                    view.findViewById<CheckBox>(R.id.cbxCompletado).setOnCheckedChangeListener { _, isChecked ->
                        if(isChecked){
                            marcarCompletado(ejercicio, usuario)
                        } else{

                        }
                    }

                   view.findViewById<Button>(R.id.btnPerfil).setOnClickListener {
                      findNavController().navigate(
                          R.id.action_ejercicio_detalle_fragment_to_perfil_fragment
                      )
                   }

                   view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
                        findNavController().navigateUp()
                   }
                }
            }
        }


        return view
    }


    private fun marcarCompletado(ejercicio: Ejercicio, usuario: Usuario){
        val ordenEjerSel = ejercicio.orden
        val workoutId = ejercicio.workoutId

        viewLifecycleOwner.lifecycleScope.launch (Dispatchers.IO){
            val listaEjercicios: List<Ejercicio> = db.getEjercicioDao().getByWorkout(workoutId)

            if (listaEjercicios.isNotEmpty()){
                for (h in listaEjercicios){
                    if(h.orden <= ordenEjerSel){
                        val ejerComp = EjercicioCompletado(usuarioId = usuario.id, ejercicioId = h.id)
                        db.getEjercicioCompletadoDao().insert(ejerComp)
                    }
                }
            }
        }
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment EjercicioFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DetalleEjercicioFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}