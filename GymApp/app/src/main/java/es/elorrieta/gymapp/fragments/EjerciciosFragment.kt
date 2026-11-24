package es.elorrieta.gymapp.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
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
import es.elorrieta.gymapp.utils.CabeceraHelper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.ImageButton
import es.elorrieta.gymapp.bd.entidades.WorkoutCompletado

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class EjerciciosFragment : Fragment(),
    AdapterView.OnItemSelectedListener {

    private var param1: String? = null
    private var param2: String? = null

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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }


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
        CabeceraHelper.configurar(this, view, "Ejercicios")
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


    // ==========================================
    // CARGAR EJERCICIOS DE ROOM
    // ==========================================

    private fun cargarEjercicios() {

        btnCompletar.isEnabled = false
        btnDesmarcar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            // Obtener los ejercicios del workout
            listaEjercicios = withContext(Dispatchers.IO) {

                db.getEjercicioDao().getByWorkout(workoutId)
            }

            // Obtener los ejercicios completados por el usuario
            idsCompletados = withContext(Dispatchers.IO) {

                db.getEjercicioCompletadoDao()
                    .getIdsCompletados(usuarioId)
            }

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


    // ==========================================
    // OBTENER LOS TIPOS DE EJERCICIOS
    // ==========================================

    private fun transformarTipos(
        lista: List<Ejercicio>
    ): List<String> {

        val set = mutableSetOf<String>()

        for (ejercicio in lista) {
            set.add(ejercicio.tipo)
        }

        val tiposOrdenados = set.sorted()

        val tipos = mutableListOf<String>()

        tipos.add(
            getString(R.string.ejercicios_todos)
        )

        for (tipo in tiposOrdenados) {
            tipos.add(tipo)
        }

        return tipos
    }


    // ==========================================
    // CONFIGURAR SPINNER
    // ==========================================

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


    // ==========================================
    // FILTRAR EJERCICIOS POR TIPO
    // ==========================================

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

                if (ejercicio.tipo == tipoSeleccionado) {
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


    // ==========================================
    // EVENTOS DEL SPINNER
    // ==========================================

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


    // ==========================================
    // COMPLETAR WORKOUT
    // ==========================================

    private fun completarWorkout() {

        if (listaEjercicios.isEmpty()) {
            return
        }

        btnCompletar.isEnabled = false
        btnDesmarcar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {

                val dao = db.getEjercicioCompletadoDao()

                // Completar todos los ejercicios del workout
                for (ejercicio in listaEjercicios) {

                    val completado = dao.contar(
                        usuarioId,
                        ejercicio.id
                    )

                    // Evitar ejercicios duplicados
                    if (completado == 0) {

                        val ejercicioCompletado =
                            EjercicioCompletado(
                                usuarioId = usuarioId,
                                ejercicioId = ejercicio.id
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
            }

            // Obtener el progreso actualizado
            idsCompletados = withContext(Dispatchers.IO) {

                db.getEjercicioCompletadoDao()
                    .getIdsCompletados(usuarioId)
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


    // ==========================================
    // DESMARCAR WORKOUT
    // ==========================================

    private fun desmarcarWorkout() {

        if (listaEjercicios.isEmpty()) {
            return
        }

        btnCompletar.isEnabled = false
        btnDesmarcar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {

                val dao = db.getEjercicioCompletadoDao()

                // Desmarcar todos los ejercicios del workout
                for (ejercicio in listaEjercicios) {

                    dao.borrar(
                        usuarioId,
                        ejercicio.id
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
            }

            // Obtener el progreso actualizado
            idsCompletados = withContext(Dispatchers.IO) {

                db.getEjercicioCompletadoDao()
                    .getIdsCompletados(usuarioId)
            }

            // Actualizar RecyclerView sin perder el filtro
            aplicarFiltro()
            actualizarNivelCabecera()
            // Actualizar el nivel de la cabecera
            CabeceraHelper.configurar(
                this@EjerciciosFragment,
                requireView(),
                "Ejercicios"
            )
            Toast.makeText(
                requireContext(),
                R.string.ejercicios_workout_desmarcado,
                Toast.LENGTH_SHORT
            ).show()

            btnCompletar.isEnabled = true
            btnDesmarcar.isEnabled = true
        }
    }


    // ==========================================
    // ABRIR DETALLE DEL EJERCICIO
    // ==========================================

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

            val usuario = withContext(Dispatchers.IO) {
                db.getUsuarioDao().getById(usuarioId)
            }

            if (usuario != null) {

                val txtNivel = requireView()
                    .findViewById<TextView>(R.id.txtNivelCabecera)

                txtNivel.text = "Nivel ${usuario.nivel}"
            }
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: String, param2: String) =

            EjerciciosFragment().apply {

                arguments = Bundle().apply {

                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}