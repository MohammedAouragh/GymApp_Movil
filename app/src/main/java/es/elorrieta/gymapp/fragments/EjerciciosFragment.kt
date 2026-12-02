package es.elorrieta.gymapp.fragments

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.adapters.EjercicioAdapter
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.bd.entidades.EjercicioCompletado
import es.elorrieta.gymapp.bd.entidades.WorkoutCompletado
import es.elorrieta.gymapp.utils.CabeceraHelper
import es.elorrieta.gymapp.utils.TraductorEjercicios
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EjerciciosFragment : Fragment(),
    AdapterView.OnItemSelectedListener {

    // Base de datos y adapter
    private lateinit var db: GymDatabase
    private lateinit var eAdapter: EjercicioAdapter

    // Componentes de la interfaz
    private lateinit var recyclerEjercicios: RecyclerView
    private lateinit var spinner: Spinner
    private lateinit var txtSinEjercicios: TextView
    private lateinit var btnCompletar: Button
    private lateinit var btnDesmarcar: Button

    // Identificadores
    private var workoutId: Long = -1L
    private var usuarioId: Long = -1L

    // Listas de ejercicios
    private var listaEjercicios: List<Ejercicio> = emptyList()
    private var idsCompletados: List<Long> = emptyList()



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(
            R.layout.fragment_ejercicios,
            container,
            false
        )
    }


    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        // Cabecera de la pantalla
        CabeceraHelper.configurar(
            this, view, getString(R.string.ejercicios_titulo)
        )
        // Botón perfil
        val btnPerfil = view.findViewById<ImageButton>(R.id.btnPerfil)

        btnPerfil.setOnClickListener {
            findNavController().navigate(
                R.id.action_ejerciciosFragment_to_perfilFragment
            )
        }


        // Obtener el workout seleccionado
        workoutId = requireArguments().getLong("workoutId", -1L)

        // Obtener el usuario actual
        val prefs = requireContext().getSharedPreferences(
            "gymapp_prefs",
            Context.MODE_PRIVATE
        )

        usuarioId = prefs.getLong("usuarioId", -1L)

        // Comprobar los identificadores
        if (workoutId == -1L || usuarioId == -1L) {

            Toast.makeText(
                requireContext(),
                R.string.ejercicios_error_datos,
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
            return
        }

        // Obtener los componentes
        recyclerEjercicios = view.findViewById(R.id.recyclerEjercicios)
        spinner = view.findViewById(R.id.spinnerTipoEjercicio)
        txtSinEjercicios = view.findViewById(R.id.txtSinEjercicios)
        btnCompletar = view.findViewById(R.id.btnCompletarWorkout)
        btnDesmarcar = view.findViewById(R.id.btnDesmarcarWorkout)

        val btnVolver = view.findViewById<Button>(
            R.id.btnVolverEjercicios
        )

        // Configurar RecyclerView
        eAdapter = EjercicioAdapter(
            emptyList(),
            emptyList()
        ) { ejercicio ->

            abrirDetalleEjercicio(ejercicio)
        }

        recyclerEjercicios.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerEjercicios.adapter = eAdapter

        // Botón completar workout
        btnCompletar.setOnClickListener {
            // create() devuelve null si no puede cargar el sonido: con ?. la app no se cierra
            val sonido = MediaPlayer.create(requireContext(), R.raw.missionsuccess)

            sonido?.setOnCompletionListener {
                it.release()
            }

            sonido?.start()

            completarWorkout()
        }

        // Botón desmarcar workout
        btnDesmarcar.setOnClickListener {
            desmarcarWorkout()
        }

        // Botón volver
        btnVolver.setOnClickListener {
            findNavController().navigateUp()
        }

        // Cargar ejercicios de Room
        cargarEjercicios()
    }




    private fun cargarEjercicios() {

        btnCompletar.isEnabled = false
        btnDesmarcar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            // Obtener los ejercicios del workout
            // (si la consulta falla, el catch devuelve null y la app no se cierra)
            val ejercicios = withContext(Dispatchers.IO) {
                try {
                    db.getEjercicioDao().getByWorkout(workoutId)
                } catch (_: Exception) {
                    null
                }
            }

            // Obtener los ejercicios completados por el usuario
            val completados = withContext(Dispatchers.IO) {
                try {
                    db.getEjercicioCompletadoDao()
                        .getIdsCompletados(usuarioId)
                } catch (_: Exception) {
                    null
                }
            }

            // Error en alguna consulta: avisamos y los botones siguen desactivados
            if (ejercicios == null || completados == null) {

                Toast.makeText(
                    requireContext(),
                    R.string.error_bd,
                    Toast.LENGTH_SHORT
                ).show()

                return@launch
            }

            listaEjercicios = ejercicios
            idsCompletados = completados

            // Configurar el spinner
            configurarFiltro()

            // Mostrar los ejercicios
            aplicarFiltro()

            // Comprobar si hay ejercicios
            if (listaEjercicios.isEmpty()) {

                Toast.makeText(
                    requireContext(),
                    R.string.ejercicios_sin_resultados,
                    Toast.LENGTH_SHORT
                ).show()

                btnCompletar.isEnabled = false
                btnDesmarcar.isEnabled = false

            } else {

                btnCompletar.isEnabled = true
                btnDesmarcar.isEnabled = true
            }
        }
    }



    private fun transformarTipos(
        lista: List<Ejercicio>
    ): List<String> {

        val set = mutableSetOf<String>()

        for ((_, _, _, tipo) in lista) {
            set.add(tipo)
        }

        val tiposOrdenados = set.sorted()

        val tipos = mutableListOf<String>()

        tipos.add(
            getString(R.string.ejercicios_todos)
        )

        for (tipo in tiposOrdenados) {
            tipos.add(
                TraductorEjercicios.traducirTipo(
                    requireContext(), tipo
                )
            )
        }

        return tipos
    }


    private fun configurarFiltro() {

        val tipos = transformarTipos(listaEjercicios)

        ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            tipos

        ).also { spinnerAdapter ->

            spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinner.adapter = spinnerAdapter

            spinner.onItemSelectedListener =
                this@EjerciciosFragment
        }
    }


    private fun aplicarFiltro() {

        val listaFiltrada = mutableListOf<Ejercicio>()

        // Mostrar todos los ejercicios
        if (spinner.selectedItemPosition <= 0) {

            for (ejercicio in listaEjercicios) {
                listaFiltrada.add(ejercicio)
            }

        } else {

            val tipoSeleccionado = spinner.selectedItem.toString()

            // Mostrar los ejercicios del tipo seleccionado
            for (ejercicio in listaEjercicios) {

                val tipoTraducido = TraductorEjercicios.traducirTipo(
                    requireContext(), ejercicio.tipo
                )

                if (tipoTraducido == tipoSeleccionado) {
                    listaFiltrada.add(ejercicio)
                }
            }
        }

        // Actualizar el adapter
        eAdapter.actualizarLista(
            listaFiltrada,
            idsCompletados
        )

        // Mostrar mensaje si no hay ejercicios
        if (listaFiltrada.isEmpty()) {

            txtSinEjercicios.visibility = View.VISIBLE
            recyclerEjercicios.visibility = View.GONE

        } else {

            txtSinEjercicios.visibility = View.GONE
            recyclerEjercicios.visibility = View.VISIBLE
        }
    }


    override fun onItemSelected(
        parent: AdapterView<*>?,
        view: View?,
        position: Int,
        id: Long
    ) {

        aplicarFiltro()
    }


    override fun onNothingSelected(
        parent: AdapterView<*>?
    ) {
    }




    private fun completarWorkout() {

        if (listaEjercicios.isEmpty()) {
            return
        }

        btnCompletar.isEnabled = false
        btnDesmarcar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            // correcto = true si se guarda todo bien; si ROOM falla, el catch devuelve false
            val correcto = withContext(Dispatchers.IO) {
                try {

                    val dao = db.getEjercicioCompletadoDao()

                    // Completar todos los ejercicios del workout
                    for ((id1) in listaEjercicios) {

                        val completado = dao.contar(
                            usuarioId,
                            id1
                        )

                        // Evitar ejercicios duplicados
                        if (completado == 0) {

                            val ejercicioCompletado =
                                EjercicioCompletado(
                                    usuarioId = usuarioId,
                                    ejercicioId = id1
                                )

                            dao.insert(ejercicioCompletado)
                        }
                    }

                    // Registrar el workout como completado
                    val workoutCompletadoDao = db.getWorkoutCompletadoDao()

                    if (workoutCompletadoDao.contar(usuarioId, workoutId) == 0) {

                        val workoutCompletado = WorkoutCompletado(
                            usuarioId = usuarioId,
                            workoutId = workoutId
                        )

                        workoutCompletadoDao.insert(workoutCompletado)
                    }

                    // Actualizar el nivel del usuario
                    val usuarioDao = db.getUsuarioDao()
                    val usuario = usuarioDao.getById(usuarioId)

                    val nivelMaximo = workoutCompletadoDao.getNivelMaximo(usuarioId)

                    if (usuario != null && nivelMaximo != null) {

                        if (nivelMaximo > usuario.nivel) {

                            usuario.nivel = nivelMaximo
                            usuarioDao.update(usuario)
                        }
                    }

                    true
                } catch (_: Exception) {
                    false
                }
            }

            // Error al guardar: avisamos y volvemos a activar los botones
            if (!correcto) {

                Toast.makeText(
                    requireContext(),
                    R.string.error_bd,
                    Toast.LENGTH_SHORT
                ).show()

                btnCompletar.isEnabled = true
                btnDesmarcar.isEnabled = true
                return@launch
            }

            // Obtener el progreso actualizado
            idsCompletados = withContext(Dispatchers.IO) {
                try {
                    db.getEjercicioCompletadoDao()
                        .getIdsCompletados(usuarioId)
                } catch (_: Exception) {
                    idsCompletados
                }
            }

            // Actualizar RecyclerView sin perder el filtro
            aplicarFiltro()
            actualizarNivelCabecera()
            Toast.makeText(
                requireContext(),
                R.string.ejercicios_workout_completado,
                Toast.LENGTH_SHORT
            ).show()

            btnCompletar.isEnabled = true
            btnDesmarcar.isEnabled = true
        }
    }

    private fun desmarcarWorkout() {

        if (listaEjercicios.isEmpty()) {
            return
        }

        btnCompletar.isEnabled = false
        btnDesmarcar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            // correcto = true si se guarda todo bien; si ROOM falla, el catch devuelve false
            val correcto = withContext(Dispatchers.IO) {
                try {

                    val dao = db.getEjercicioCompletadoDao()

                    // Desmarcar todos los ejercicios del workout
                    for ((id1) in listaEjercicios) {

                        dao.borrar(
                            usuarioId,
                            id1
                        )
                    }

                    // Desmarcar el workout
                    val workoutCompletadoDao = db.getWorkoutCompletadoDao()

                    workoutCompletadoDao.borrar(usuarioId, workoutId)

                    // Recalcular el nivel del usuario
                    val usuarioDao = db.getUsuarioDao()
                    val usuario = usuarioDao.getById(usuarioId)

                    val nivelMaximo = workoutCompletadoDao.getNivelMaximo(usuarioId) ?: 0

                    if (usuario != null) {

                        if (usuario.nivel != nivelMaximo) {

                            usuario.nivel = nivelMaximo
                            usuarioDao.update(usuario)
                        }
                    }

                    true
                } catch (_: Exception) {
                    false
                }
            }

            // Error al guardar: avisamos y volvemos a activar los botones
            if (!correcto) {

                Toast.makeText(
                    requireContext(),
                    R.string.error_bd,
                    Toast.LENGTH_SHORT
                ).show()

                btnCompletar.isEnabled = true
                btnDesmarcar.isEnabled = true
                return@launch
            }

            // Obtener el progreso actualizado
            // (si falla, nos quedamos con la lista que ya teníamos)
            idsCompletados = withContext(Dispatchers.IO) {
                try {
                    db.getEjercicioCompletadoDao()
                        .getIdsCompletados(usuarioId)
                } catch (_: Exception) {
                    idsCompletados
                }
            }

            // Actualizar RecyclerView sin perder el filtro
            aplicarFiltro()
            actualizarNivelCabecera()

            Toast.makeText(
                requireContext(),
                R.string.ejercicios_workout_desmarcado,
                Toast.LENGTH_SHORT
            ).show()

            btnCompletar.isEnabled = true
            btnDesmarcar.isEnabled = true
        }
    }


    private fun abrirDetalleEjercicio(ejercicio: Ejercicio) {

        val bundle = Bundle()

        bundle.putLong("ejercicioId", ejercicio.id)

        findNavController().navigate(
            R.id.action_ejerciciosFragment_to_detalleEjercicioFragment,
            bundle
        )
    }
    private fun actualizarNivelCabecera() {

        viewLifecycleOwner.lifecycleScope.launch {

            // Si la consulta falla, el catch devuelve null y el nivel se queda como estaba
            val usuario = withContext(Dispatchers.IO) {
                try {
                    db.getUsuarioDao().getById(usuarioId)
                } catch (_: Exception) {
                    null
                }
            }

            if (usuario != null) {

                val txtNivel = requireView()
                    .findViewById<TextView>(R.id.txtNivelCabecera)

                txtNivel.text = getString(R.string.nivel_usuario, usuario.nivel)
            }
        }
    }


}