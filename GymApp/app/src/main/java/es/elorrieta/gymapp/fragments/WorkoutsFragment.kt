package es.elorrieta.gymapp.fragments

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Workout
import es.elorrieta.gymapp.domain.model.Nivel
import es.elorrieta.gymapp.adapters.WorkoutAdapter
import es.elorrieta.gymapp.utils.CabeceraHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class WorkoutsFragment : Fragment(), AdapterView.OnItemSelectedListener {

    private lateinit var wAdapter: WorkoutAdapter
    private lateinit var db: GymDatabase
    private lateinit var recyclerWorkouts: RecyclerView
    private var param1: String? = null
    private var param2: String? = null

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
        return inflater.inflate(R.layout.fragment_workouts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        CabeceraHelper.configurar(
            this, view, getString(R.string.xml_titulo_workouts)
        )

        val btnEntrenador = view.findViewById<Button>(R.id.btnEntrenador)

        val prefs = requireContext().getSharedPreferences(
            "gymapp_prefs", Context.MODE_PRIVATE
        )

        val usuarioId = prefs.getLong("usuarioId", -1L)

        viewLifecycleOwner.lifecycleScope.launch {

            val usuario = withContext(Dispatchers.IO) {
                db.getUsuarioDao().getById(usuarioId)
            }

            if (usuario != null && usuario.tipo == "entrenador") {
                btnEntrenador.visibility = View.VISIBLE
            } else {
                btnEntrenador.visibility = View.GONE
            }
        }

        btnEntrenador.setOnClickListener {
            findNavController().navigate(
                R.id.action_workoutsFragment_to_entrenadorFragment
            )
        }

        val btnRegresar = view.findViewById<ImageButton>(R.id.btnRegresar)

        btnRegresar.setOnClickListener {
            findNavController().navigateUp()
        }

        val btnPerfil = view.findViewById<ImageButton>(R.id.btnPerfil)

        btnPerfil.setOnClickListener {
            findNavController().navigate(
                R.id.action_workoutsFragment_to_perfilFragment
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {

            val listaWorkouts = withContext(Dispatchers.IO) {
                db.getWorkoutDao().getAll()
            }

            // Calcular los porcentajes de ejercicios completados
            val porcentajes = withContext(Dispatchers.IO) {
                calcularPorcentajes(listaWorkouts, usuarioId)
            }

            wAdapter = WorkoutAdapter(listaWorkouts, porcentajes) { workout ->

                val bundle = Bundle()
                bundle.putLong("workoutId", workout.id)

                findNavController().navigate(
                    R.id.action_workoutsFragment_to_ejerciciosFragment,
                    bundle
                )
            }

            recyclerWorkouts = view.findViewById(R.id.listaDeReciclamiento)
            recyclerWorkouts.layoutManager = LinearLayoutManager(requireContext())
            recyclerWorkouts.adapter = wAdapter

            val spinner: Spinner = view.findViewById(R.id.spinnerFiltro)
            val niveles = transformarNiveles(listaWorkouts)

            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                niveles
            ).also { spinnerAdapter ->

                spinnerAdapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                )

                spinner.adapter = spinnerAdapter
                spinner.onItemSelectedListener = this@WorkoutsFragment
            }
        }
    }

    // Calcular el porcentaje de ejercicios completados de cada workout
    private fun calcularPorcentajes(
        lista: List<Workout>,
        usuarioId: Long
    ): Map<Long, Int> {

        val porcentajes = mutableMapOf<Long, Int>()

        for (workout in lista) {

            val total = db.getEjercicioDao()
                .contarDeWorkout(workout.id)

            val completados = db.getEjercicioCompletadoDao()
                .contarDeWorkout(usuarioId, workout.id)

            val porcentaje = if (total > 0) {
                completados * 100 / total
            } else {
                0
            }

            porcentajes[workout.id] = porcentaje
        }

        return porcentajes
    }

    fun transformarNiveles(lista: List<Workout>): List<Nivel> {

        val set = mutableSetOf<Int>()

        for (w in lista) {
            set.add(w.nivel)
        }

        val nivelesOrdenados = set.sorted()
        val niveles = mutableListOf<Nivel>()

        niveles.add(
            Nivel(100, getString(R.string.todos_los_niveles))
        )

        for (n in nivelesOrdenados) {
            niveles.add(
                Nivel(n, getString(R.string.msg_workouts_nivel_workout, n))
            )
        }

        return niveles
    }

    override fun onItemSelected(
        parent: AdapterView<*>?,
        view: View?,
        position: Int,
        id: Long
    ) {

        val nivelSeleccionado = parent?.getItemAtPosition(position) as Nivel

        viewLifecycleOwner.lifecycleScope.launch {

            val listaWorkouts = withContext(Dispatchers.IO) {

                if (nivelSeleccionado.valor == 100) {
                    db.getWorkoutDao().getAll()
                } else {
                    db.getWorkoutDao().getByNivel(nivelSeleccionado.valor)
                }
            }

            wAdapter.actualizarLista(listaWorkouts)
        }
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            WorkoutsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}