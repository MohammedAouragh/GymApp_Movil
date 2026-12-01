package es.elorrieta.gymapp.fragments

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.bd.entidades.EjercicioCompletado
import es.elorrieta.gymapp.bd.entidades.Usuario
import es.elorrieta.gymapp.bd.entidades.WorkoutCompletado
import es.elorrieta.gymapp.utils.TraductorEjercicios
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetalleEjercicioFragment : Fragment() {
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

        txtNivelUsu = view.findViewById(R.id.txt_nivel_usuario)
        txtNombreEjer = view.findViewById(R.id.txt_nombre_ejercicio)
        txtDescripEjer = view.findViewById(R.id.txt_descripcion_ejercicio)
        txtTipoEjer = view.findViewById(R.id.txt_tipo_ejercicio)
        txtTiempoEjer = view.findViewById(R.id.txt_tiempo_estimado_ejercicio)
        txtEstadoEjer = view.findViewById(R.id.txtEstadoEjercicio)
        cbxCompletado = view.findViewById(R.id.cbxCompletado)
        btnPerfil = view.findViewById(R.id.btnPerfil)
        btnVolver = view.findViewById(R.id.btnVolver)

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
            // La casilla no se puede pulsar hasta que lleguen los datos (cargarDatos la activa)
            cbxCompletado.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                cargarDatos()
            }

            cbxCompletado.setOnClickListener {
                // Desactivamos la casilla mientras se guarda, para no pulsar dos veces
                cbxCompletado.isEnabled = false

                if(cbxCompletado.isChecked){
                    // create() devuelve null si no puede cargar el sonido: con ?. la app no se cierra
                    val sonido = MediaPlayer.create(requireContext(), R.raw.correct)

                    sonido?.setOnCompletionListener {
                        it.release()
                    }

                    sonido?.start()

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

    private fun desmarcarCompleto(ejerSel: Ejercicio, usuario: Usuario) {
        val ejerSelOrden = ejerSel.orden

        viewLifecycleOwner.lifecycleScope.launch {
            // correcto = true si se guarda todo bien; si ROOM falla, el catch devuelve false
            val correcto = withContext(Dispatchers.IO){
                try {
                    // obtener todos los ejercicios en orden de serie
                    val listaEjercicios: List<Ejercicio> = db.getEjercicioDao().getByWorkout(ejerSel.workoutId)

                    if (listaEjercicios.isNotEmpty()){
                        val primero = listaEjercicios[0]
                        if(ejerSelOrden == primero.orden){

                            // marcamos los ejercicios, todos, como incompletos
                            for((id1) in listaEjercicios){
                                val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id,
                                    id1
                                ) == 1
                                if(completado){
                                    db.getEjercicioCompletadoDao().borrar(usuario.id, id1)
                                }
                            }

                            // marcamos workout como incompleto
                            val workCompleto: Boolean = db.getWorkoutCompletadoDao().contar(usuario.id, ejerSel.workoutId) == 1
                            if(workCompleto){
                                db.getWorkoutCompletadoDao().borrar(usuario.id, ejerSel.workoutId)
                            }


                            // Recalcular el nivel del usuario
                            val nivelMaximo = db.getWorkoutCompletadoDao().getNivelMaximo(usuario.id) ?: 0

                            if (usuario.nivel != nivelMaximo) {
                                usuario.nivel = nivelMaximo
                                db.getUsuarioDao().update(usuario)
                            }

                        } else{
                            for((id1, _, _, _, _, _, orden) in listaEjercicios){
                                val ejerCompleto: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id,
                                    id1
                                ) == 1
                                if(orden >= ejerSelOrden && ejerCompleto){
                                    db.getEjercicioCompletadoDao().borrar(usuario.id, id1)
                                }
                            }

                            // marcamos el workout como incompleto, si es que lo está
                            val workCompleto: Boolean = db.getWorkoutCompletadoDao().contar(usuario.id, ejerSel.workoutId) == 1
                            if(workCompleto){
                                db.getWorkoutCompletadoDao().borrar(usuario.id, ejerSel.workoutId)
                            }

                            // Recalcular el nivel del usuario
                            val nivelMaximo = db.getWorkoutCompletadoDao().getNivelMaximo(usuario.id) ?: 0

                            if (usuario.nivel != nivelMaximo) {
                                usuario.nivel = nivelMaximo
                                db.getUsuarioDao().update(usuario)
                            }
                        }

                    }

                    true
                } catch (_: Exception) {
                    false
                }
            }

            // Si no se ha podido guardar, avisamos. cargarDatos() vuelve a leer ROOM
            // y la casilla muestra otra vez el estado real
            if (!correcto) {
                Toast.makeText(
                    requireContext(),
                    R.string.error_bd,
                    Toast.LENGTH_SHORT
                ).show()
            }

            cargarDatos()
        }

    }

    private suspend fun cargarDatos() {

        // Buscamos el ejercicio y el usuario en ROOM (sin !!, que cerraba la app si no existían).
        // Si no existen o falla la consulta, recibimos null
        val ejercicioBd = withContext(Dispatchers.IO) {
            try {
                db.getEjercicioDao().getById(ejercicioId)
            } catch (_: Exception) {
                null
            }
        }

        val usuarioBd = withContext(Dispatchers.IO) {
            try {
                db.getUsuarioDao().getById(usuarioId)
            } catch (_: Exception) {
                null
            }
        }

        // Si falta alguno, mostramos el mensaje de error y volvemos a la lista
        if (ejercicioBd == null || usuarioBd == null) {

            Toast.makeText(
                requireContext(),
                R.string.ejercicio_detalles_error_cargar,
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
            return
        }

        ejercicio = ejercicioBd
        usuario = usuarioBd

        // (si falla esta consulta, el ejercicio se muestra como pendiente)
        val completado: Boolean = withContext(Dispatchers.IO) {
            try {
                db.getEjercicioCompletadoDao()
                    .contar(usuario.id, ejercicio.id) == 1
            } catch (_: Exception) {
                false
            }
        }

        txtNivelUsu.text = getString(
            R.string.msg_frg_ejercicio_nivel_usuario,
            usuario.nivel
        )

        // Datos del ejercicio traducidos
        txtNombreEjer.text = TraductorEjercicios.traducirNombre(
            requireContext(),
            ejercicio.nombre
        )

        txtDescripEjer.text = TraductorEjercicios.traducirDescripcion(
            requireContext(),
            ejercicio.descripcion
        )

        txtTipoEjer.text = TraductorEjercicios.traducirTipo(
            requireContext(),
            ejercicio.tipo
        )

        txtTiempoEjer.text = getString(
            R.string.val_frg_ejercicio_tiempo_estimado,
            ejercicio.tiempoEstimado
        )

        cbxCompletado.isChecked = completado

        txtEstadoEjer.text = if (completado) {
            getString(R.string.ejercicios_completado)
        } else {
            getString(R.string.ejercicios_pendiente)
        }

        // Datos cargados: ya se puede pulsar la casilla
        cbxCompletado.isEnabled = true
    }

    private fun marcarCompletado(ejercicio: Ejercicio, usuario: Usuario){
        val ordenEjerSel = ejercicio.orden

        viewLifecycleOwner.lifecycleScope.launch {

            // correcto = true si se guarda todo bien; si ROOM falla, el catch devuelve false
            val correcto = withContext(Dispatchers.IO){
                try {
                    val listaEjercicios: List<Ejercicio> =  db.getEjercicioDao().getByWorkout(ejercicio.workoutId)

                    if (listaEjercicios.isNotEmpty()){
                        val ultimo = listaEjercicios[listaEjercicios.size - 1]
                        // si el ejercicio es el ultimo...
                        if (ordenEjerSel == ultimo.orden){
                            // marcar todos los ejercicios como completados
                            for ((id1) in listaEjercicios){
                                // primero comprobar si ya está completado
                                val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id,
                                    id1
                                ) == 1

                                if(!completado){
                                    val ejerComp = EjercicioCompletado(usuarioId = usuario.id, ejercicioId = id1)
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
                            val usuarioActual = db.getUsuarioDao().getById(usuario.id)
                            val nivelMaximo = db.getWorkoutCompletadoDao().getNivelMaximo(usuario.id)
                            if (usuarioActual != null && nivelMaximo != null && nivelMaximo > usuarioActual.nivel) {
                                usuarioActual.nivel = nivelMaximo
                                db.getUsuarioDao().update(usuarioActual)
                            }

                        } else{
                            for ((id1, _, _, _, _, _, orden) in listaEjercicios){
                                // primero comprobar si ya está completado
                                val completado: Boolean = db.getEjercicioCompletadoDao().contar(usuario.id,
                                    id1
                                ) == 1

                                if(orden <= ordenEjerSel && !completado){
                                    val ejerComp = EjercicioCompletado(usuarioId = usuario.id, ejercicioId = id1)
                                    db.getEjercicioCompletadoDao().insert(ejerComp)
                                }
                            }
                        }

                    }

                    true
                } catch (_: Exception) {
                    false
                }
            }

            // Si no se ha podido guardar, avisamos. cargarDatos() vuelve a leer ROOM
            // y la casilla muestra otra vez el estado real
            if (!correcto) {
                Toast.makeText(
                    requireContext(),
                    R.string.error_bd,
                    Toast.LENGTH_SHORT
                ).show()
            }

            cargarDatos()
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