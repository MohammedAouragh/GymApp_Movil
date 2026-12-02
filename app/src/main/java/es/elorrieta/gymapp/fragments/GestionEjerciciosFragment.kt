package es.elorrieta.gymapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.adapters.GestionEjercicioAdapter
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.bd.entidades.Workout
import es.elorrieta.gymapp.databinding.FragmentGestionEjerciciosBinding
import es.elorrieta.gymapp.utils.CabeceraHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import es.elorrieta.gymapp.utils.TraductorEjercicios
// lista los ejercicios del workout elegido, con los botones Editar y Borrar en cada fila.

class GestionEjerciciosFragment : Fragment() {


    private lateinit var binding: FragmentGestionEjerciciosBinding
    private lateinit var db: GymDatabase
    private lateinit var adapter: GestionEjercicioAdapter
    private var listaWorkouts = listOf<Workout>()
    private var workoutActual: Workout? = null

    // Posicion del workout elegido en el Spinner. Se guarda aqui para que,
    // al volver del formulario, siga elegido el mismo workout.
    private var posicionWorkout = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentGestionEjerciciosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        // Cabecera comun
        CabeceraHelper.configurar(this, view, getString(R.string.gestionar_ejercicios))

        // RecyclerView: cada fila tiene un boton Editar y otro Borrar
        adapter = GestionEjercicioAdapter(
            emptyList(),
            alEditar = { ejercicio -> abrirFormulario(ejercicio.id) },
            alBorrar = { ejercicio -> confirmarBorrado(ejercicio) }
        )
        binding.rvEjercicios.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEjercicios.adapter = adapter

        // Al elegir un workout en el Spinner se cargan sus ejercicios
        binding.spinnerWorkouts.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?, vista: View?, position: Int, id: Long
                ) {
                    posicionWorkout = position
                    workoutActual = listaWorkouts[position]
                    cargarEjercicios()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }

        // + Nuevo ejercicio: abre el formulario vacio (id 0)
        binding.btnNuevoEjercicio.setOnClickListener { abrirFormulario(0L) }

        binding.btnRegresar.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.cabecera.btnPerfil.setOnClickListener {
            findNavController().navigate(
                GestionEjerciciosFragmentDirections.actionGestionEjerciciosFragmentToPerfilFragment()
            )
        }

        cargarWorkouts()
    }

    // ==================== READ: workouts del Spinner ====================
    private fun cargarWorkouts() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val workouts = db.getWorkoutDao().getAll()

                launch(Dispatchers.Main) {
                    listaWorkouts = workouts

                    if (workouts.isEmpty()) {
                        // Sin workouts no se pueden crear ejercicios
                        binding.btnNuevoEjercicio.isEnabled = false
                        binding.tvNumEjercicios.visibility = View.GONE
                        binding.tvSinEjercicios.text = getString(R.string.gestej_sin_workouts)
                        binding.tvSinEjercicios.visibility = View.VISIBLE
                    } else {
                        // En el Spinner sale solo el nombre
                        val nombres = mutableListOf<String>()
                        for (workout in workouts) {
                            nombres.add(TraductorEjercicios.traducirWorkout(requireContext(), workout.nombre))
                        }
                        val spinnerAdapter = ArrayAdapter(
                            requireContext(), R.layout.item_spinner_workout, nombres
                        )
                        spinnerAdapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                        )
                        binding.spinnerWorkouts.adapter = spinnerAdapter

                        // Al volver del formulario, dejamos elegido el mismo workout
                        if (posicionWorkout >= workouts.size) {
                            posicionWorkout = 0
                        }
                        binding.spinnerWorkouts.setSelection(posicionWorkout)
                    }
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    // ==================== READ: ejercicios del workout ====================
    private fun cargarEjercicios() {
        val workout = workoutActual
        if (workout != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val ejercicios = db.getEjercicioDao().getByWorkout(workout.id)

                    launch(Dispatchers.Main) {
                        adapter.actualizarLista(ejercicios)

                        if (ejercicios.isEmpty()) {
                            // Sin ejercicios: mensaje en lugar de la lista
                            binding.tvNumEjercicios.visibility = View.GONE
                            binding.rvEjercicios.visibility = View.GONE
                            binding.tvSinEjercicios.text = getString(R.string.gestej_sin_ejercicios)
                            binding.tvSinEjercicios.visibility = View.VISIBLE
                        } else {
                            // Ejercicios en orden de serie
                            binding.tvNumEjercicios.text =
                                getString(R.string.gestej_num_ejercicios, ejercicios.size)
                            binding.tvNumEjercicios.visibility = View.VISIBLE
                            binding.rvEjercicios.visibility = View.VISIBLE
                            binding.tvSinEjercicios.visibility = View.GONE
                        }
                    }
                } catch (_: Exception) {
                    launch(Dispatchers.Main) {
                        mostrarMensaje(getString(R.string.gestej_error_bd))
                    }
                }
            }
        }
    }

    // ==================== CREATE / UPDATE: abrir el formulario ====================
    private fun abrirFormulario(ejercicioId: Long) {
        val workout = workoutActual
        if (workout == null) {
            mostrarMensaje(getString(R.string.gestej_sin_workouts))
        } else {
            // Safe Args: pasamos el id del ejercicio y el del workout a la otra pantalla
            findNavController().navigate(
                GestionEjerciciosFragmentDirections
                    .actionGestionEjerciciosFragmentToEjercicioFormFragment(ejercicioId, workout.id)
            )
        }
    }

    // ==================== DELETE  ====================================================

    // aviso antes de borrar
    private fun confirmarBorrado(ejercicio: Ejercicio) {
        val dialogo = AlertDialog.Builder(requireContext())
            .setTitle(R.string.gestej_borrar_titulo)
            .setMessage(getString(R.string.gestej_borrar_mensaje) + "\n" + ejercicio.nombre)
            .setNegativeButton(R.string.gestej_cancelar, null)
            .setPositiveButton(R.string.gestej_borrar) { _, _ -> borrarEjercicio(ejercicio) }
            .show()

        // Boton "Borrar"
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(
            ContextCompat.getColor(requireContext(), R.color.button_delete_background)
        )
    }
    private fun borrarEjercicio(ejercicio: Ejercicio) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                db.getEjercicioDao().delete(ejercicio)

                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_eliminado))
                    cargarEjercicios()   // la lista se actualiza
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }
}