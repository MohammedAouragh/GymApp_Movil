package es.elorrieta.gymapp.fragments

import android.content.Context
import android.os.Bundle
import android.util.Log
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
import kotlinx.coroutines.withContext
import kotlin.math.log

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
    private var ejercicioId: Long = -1L
    private lateinit var ejercicio: Ejercicio
    private lateinit var usuario: Usuario
    private var rootView: View? = null
    private lateinit var txtNivelUsu: TextView
    private lateinit var txtNombreEjer: TextView
    private lateinit var txtDescripEjer: TextView
    private lateinit var txtTipoEjer: TextView
    private lateinit var txtTiempoEjer: TextView
    private lateinit var txtEstadoEjer: TextView
    private lateinit var cbxCompletado: CheckBox
    private lateinit var btnPerfil: Button
    private lateinit var btnVolver: Button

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
        rootView = inflater.inflate(R.layout.fragment_detalle_ejercicio, container, false)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = GymDatabase(requireContext())

        txtNivelUsu = view.findViewById<TextView>(R.id.txt_nivel_usuario)
        txtNombreEjer = view.findViewById<TextView>(R.id.txt_nombre_ejercicio)
        txtDescripEjer = view.findViewById<TextView>(R.id.txt_descripcion_ejercicio)
        txtTipoEjer = view.findViewById<TextView>(R.id.txt_tipo_ejercicio)
        txtTiempoEjer = view.findViewById<TextView>(R.id.txt_tiempo_estimado_ejercicio)
        txtEstadoEjer = view.findViewById<TextView>(R.id.txtEstadoEjercicio)
        cbxCompletado = view.findViewById<CheckBox>(R.id.cbxCompletado)
        btnPerfil = view.findViewById<Button>(R.id.btnPerfil)
        btnVolver = view.findViewById<Button>(R.id.btnVolver)

        ejercicioId = requireArguments().getLong("ejercicioId", -1L)

        // Obtener el usuario actual
        val prefs = requireContext().getSharedPreferences(
            "gymapp_prefs",
            Context.MODE_PRIVATE
        )

        usuarioId = prefs.getLong("usuarioId", -1L)

        // Comprobar los identificadores
        if (usuarioId == -1L || ejercicioId == -1L) {

            Toast.makeText(
                requireContext(),
                R.string.ejercicio_detalles_error,
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
        } else{
            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO){
                // obtener el eejer por id
                ejercicio = db.getEjercicioDao().getById(ejercicioId)!!
               usuario = db.getUsuarioDao().getById(usuarioId)!!

                if (usuario !=null && ejercicio!=null) {
                    cargarDatos()
                    cbxCompletado.setOnCheckedChangeListener { _, isChecked ->
                        if(isChecked){
                            marcarCompletado(ejercicio, usuario)
                        } else{
                            desmarcarCompleto(ejercicio, usuario)
                        }
                    }

                    btnPerfil.setOnClickListener {
                        findNavController().navigate(
                            R.id.action_ejercicio_detalle_fragment_to_perfil_fragment
                        )
                    }

                    btnVolver.setOnClickListener {
                        findNavController().navigateUp()
                    }
                }
            }
        }

    }

    private fun desmarcarCompleto(ejerSel: Ejercicio, usuario: Usuario) {
        val ejerSelOrden = ejerSel.orden

        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO){
                // obtener todos los ejercicios en orden de serie
                val listaEjercicios: List<Ejercicio> = db.getEjercicioDao().getByWorkout(ejerSel.workoutId)

                if (listaEjercicios.isNotEmpty()){
                    val primero = listaEjercicios.get(0)
                    if(ejerSelOrden == primero.orden){

                        // marcamos los ejercicios, todos, como incompletos
                        for(ejer in listaEjercicios){
                            val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id, ejer.id) == 1
                            if(completado){
                                db.getEjercicioCompletadoDao().borrar(usuario.id, ejer.id)
                            }
                        }

                        // marcamos workout como incompleto
                        val workCompleto: Boolean = db.getWorkoutCompletadoDao().contar(usuario.id, ejerSel.workoutId) == 1
                        if(workCompleto){
                            db.getWorkoutCompletadoDao().borrar(usuario.id, ejerSel.workoutId)
                        }


                        // Recalcular el nivel del usuario
                        val nivelMaximo = db.getWorkoutCompletadoDao().getNivelMaximo(usuario.id) ?: 0

                        if (usuario != null && usuario.nivel != nivelMaximo) {
                            usuario.nivel = nivelMaximo
                            db.getUsuarioDao().update(usuario)
                        }

                    } else{
                        for(ejer in listaEjercicios){
                            val ejerCompleto: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id, ejer.id) == 1
                            if(ejer.orden >= ejerSelOrden && ejerCompleto){
                                db.getEjercicioCompletadoDao().borrar(usuario.id, ejer.id)
                            }
                        }

                        // marcamos el workout como incompleto, si es que lo esta
                        val workCompleto: Boolean = db.getWorkoutCompletadoDao().contar(usuario.id, ejerSel.workoutId) == 1
                        if(workCompleto){
                            db.getWorkoutCompletadoDao().borrar(usuario.id, ejerSel.workoutId)
                        }

                        // Recalcular el nivel del usuario
                        val nivelMaximo = db.getWorkoutCompletadoDao().getNivelMaximo(usuario.id) ?: 0

                        if (usuario != null && usuario.nivel != nivelMaximo) {
                            usuario.nivel = nivelMaximo
                            db.getUsuarioDao().update(usuario)
                        }
                    }

                }

            }
        }

    }

    private fun cargarDatos(){
        viewLifecycleOwner.lifecycleScope.launch {

            // falta cargar los datos nuevamente
            // nivel user
            txtNivelUsu.text = getString(R.string.msg_frg_ejercicio_nivel_usuario,
                usuario.nivel)

            // datos ejercicio
            txtNombreEjer.text = ejercicio.nombre
            txtDescripEjer.text = ejercicio.descripcion
            txtTipoEjer.text = ejercicio.tipo
            txtTiempoEjer.text = getString(R.string.val_frg_ejercicio_tiempo_estimado,
                ejercicio.tiempoEstimado)

            val completado: Boolean = withContext(Dispatchers.IO){
                db.getEjercicioCompletadoDao().contar(usuario.id, ejercicio.id) == 1
            }
            cbxCompletado.isChecked = completado
            txtEstadoEjer.text = if (completado) "completado" else "pendiente"
        }
    }

    private fun marcarCompletado(ejercicio: Ejercicio, usuario: Usuario){
        val ordenEjerSel = ejercicio.orden

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO){
                val listaEjercicios: List<Ejercicio> =  db.getEjercicioDao().getByWorkout(ejercicio.workoutId)

                if (listaEjercicios.isNotEmpty()){
                    val ultimo = listaEjercicios.get(listaEjercicios.size - 1)
                    // si el ejercicio es el ultimo...
                    if (ordenEjerSel == ultimo.orden){
                        // marcar todos los ejercicios como completados
                        for (ejer in listaEjercicios){
                            // primero comprobar si ya esta completado
                            val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id, ejer.id) == 1

                            if(!completado){
                                val ejerComp = EjercicioCompletado(usuarioId = usuario.id, ejercicioId = ejer.id)
                                db.getEjercicioCompletadoDao().insert(ejerComp)
                            }
                        }

                        // marcar workout como completado
                        val workoEstaCompletado = db.getWorkoutCompletadoDao().contar(usuario.id, ejercicio.workoutId) == 1
                        if (!workoEstaCompletado){
                            val workComp = WorkoutCompletado(usuarioId = usuario.id, workoutId = ejercicio.workoutId)
                            db.getWorkoutCompletadoDao().insert(workComp)
                        }

                        // Actualizar el nivel del usuario
                        val usuarioDao = db.getUsuarioDao()
                        val usuario = usuarioDao.getById(usuarioId)

                        val nivelMaximo = db.getWorkoutCompletadoDao().getNivelMaximo(usuarioId)

                        if (usuario != null && nivelMaximo != null) {

                            if (nivelMaximo > usuario.nivel) {

                                usuario.nivel = nivelMaximo
                                usuarioDao.update(usuario)
                            }
                        }

                    } else{
                        for (ejer in listaEjercicios){
                            // primero comprobar si ya esta completado
                            val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id, ejer.id) == 1

                            if(ejer.orden <= ordenEjerSel && !completado){
                                val ejerComp = EjercicioCompletado(usuarioId = usuario.id, ejercicioId = ejer.id)
                                db.getEjercicioCompletadoDao().insert(ejerComp)
                            }
                        }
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