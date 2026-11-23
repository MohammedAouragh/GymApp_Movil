package es.elorrieta.gymapp.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Workout
import es.elorrieta.gymapp.domain.model.Nivel
import es.elorrieta.gymapp.adapters.WorkoutAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [WorkoutsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class WorkoutsFragment : Fragment() , AdapterView.OnItemSelectedListener {
    // TODO: Rename and change types of parameters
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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_workouts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            // OBTENER WORKOUTS
            val listaWorkouts = withContext(Dispatchers.IO){
                db.getWorkoutDao().getAll()
            }

            // ANADIR NIVELES
            val spinner: Spinner = view.findViewById(R.id.spinnerFiltro)
            val niveles = transformarNiveles(listaWorkouts)
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                niveles
            ).also { spinnerAdapter ->
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                // aplicar el adapter al spinner
                spinner.adapter = spinnerAdapter
                spinner.onItemSelectedListener = this@WorkoutsFragment
            }

            // ANADIR LISTA WORKOUTS
            wAdapter = WorkoutAdapter(listaWorkouts)
            recyclerWorkouts = view.findViewById(R.id.listaDeReciclamiento)
            recyclerWorkouts.layoutManager = LinearLayoutManager(requireContext())
            recyclerWorkouts.adapter = wAdapter

            // REGRESAR
            val btnRegresar = view.findViewById<ImageButton>(R.id.btnRegresar)
            btnRegresar.setOnClickListener {
                findNavController().navigateUp()
            }

            // PERFIL
            val btnPerfil = view.findViewById<ImageButton>(R.id.btnPerfil)
            btnPerfil.setOnClickListener {
                findNavController().navigate(R.id.action_workoutsFragment_to_perfilFragment)
            }

            // NIVEL USUARIO
            val txtNivelUsuario = view.findViewById<TextView>(R.id.txtNivelUsuario)
            txtNivelUsuario.text = getString(R.string.msg_workouts_nivel_usuario, 99)

        }
    }


    /**
     * Transforma los niveles de los [Workout] en una lista de objetos [Nivel],
     * evitando duplicados y ordenándolos de menor a mayor.
     *
     * Cada [Nivel] contiene su valor numérico ([Nivel.valor]) y nombre ([Nivel.nombre]).
     * Se añade el valor 100 para representar todos los niveles.
     *
     * @param lista Lista de workouts.
     * @return Lista de niveles disponibles.
     */
    fun transformarNiveles(lista: List<Workout>): List<Nivel>{
        val set = mutableSetOf<Int>()

        for(w in lista){
            set.add(w.nivel)
        }

        val nivelesOrdenados = set.sorted()

        val niveles = mutableListOf<Nivel>()
        // el 100 representará todos los niveles
        niveles.add(Nivel(100, "Todos los niveles"))

        for (n in nivelesOrdenados){
            niveles.add(Nivel(n, "Nivel $n"))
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
        viewLifecycleOwner.lifecycleScope.launch()
        {
            val listaWorkouts = withContext(Dispatchers.IO){
                if (nivelSeleccionado.valor == 100){
                    db.getWorkoutDao().getAll()
                } else{
                    db.getWorkoutDao().getByNivel(nivelSeleccionado.valor)
                }
            }
            wAdapter.actualizarLista(listaWorkouts)
        }
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment WokoutsFragment.
         */
        // TODO: Rename and change types and number of parameters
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