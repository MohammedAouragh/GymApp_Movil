package es.elorrieta.gymapp.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.bd.entidades.Workout
import es.elorrieta.gymapp.databinding.FragmentGestionEjerciciosBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Entrenador › Gestionar Ejercicios: CRUD de la tabla t_ejercicios
class GestionEjerciciosFragment : Fragment() {

    // Binding: clase generada a partir de fragment_gestion_ejercicios.xml
    private lateinit var binding: FragmentGestionEjerciciosBinding

    private lateinit var db: GymDatabase

    // Datos leídos de ROOM
    private var listaWorkouts = listOf<Workout>()
    private var listaEjercicios = listOf<Ejercicio>()
    private var workoutActual: Workout? = null
    private var ejercicioSeleccionado: Ejercicio? = null

    // ==================== VIEW BINDING ====================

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

        binding.cabecera.txtTituloCabecera.text = getString(R.string.gestej_titulo)
        cargarNivelUsuario()

        binding.btnVerEjercicios.setOnClickListener { verEjercicios() }
        binding.btnAnadir.setOnClickListener { anadirEjercicio() }
        binding.btnModificar.setOnClickListener { modificarEjercicio() }
        binding.btnEliminar.setOnClickListener { eliminarEjercicio() }
        binding.btnLimpiar.setOnClickListener { limpiarCampos() }
        binding.btnRegresar.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.cabecera.btnPerfil.setOnClickListener {
            findNavController().navigate(
                GestionEjerciciosFragmentDirections.actionGestionEjerciciosFragmentToPerfilFragment()
            )
        }

        binding.lvEjercicios.setOnItemClickListener { _, _, position, _ ->
            val ejercicio = listaEjercicios[position]
            ejercicioSeleccionado = ejercicio
            binding.txtNombre.setText(ejercicio.nombre)
            binding.txtTipo.setText(ejercicio.tipo)
            binding.txtDescripcion.setText(ejercicio.descripcion)
            binding.txtTiempo.setText(ejercicio.tiempoEstimado.toString())
            binding.txtOrden.setText(ejercicio.orden.toString())
        }

        cargarWorkouts()
    }


    private fun cargarNivelUsuario() {
        val prefs = requireContext().getSharedPreferences("gymapp_prefs", Context.MODE_PRIVATE)
        val usuarioId = prefs.getLong("usuarioId", -1)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val usuario = db.getUsuarioDao().getById(usuarioId)
                launch(Dispatchers.Main) {
                    if (usuario != null) {
                        binding.cabecera.txtNivelCabecera.text = getString(R.string.nivel_usuario, usuario.nivel)
                    }
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    private fun cargarWorkouts() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val workouts = db.getWorkoutDao().getAll()

                launch(Dispatchers.Main) {
                    listaWorkouts = workouts

                    // Texto de cada opción: "Nivel 1 Cardio suave"
                    val nombres = mutableListOf<String>()
                    for ((_, nombre, nivel) in workouts) {
                        nombres.add(getString(R.string.gestej_item_workout, nivel, nombre))
                    }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, nombres)
                    binding.spinnerWorkouts.adapter = adapter

                    if (workouts.isEmpty()) {
                        mostrarMensaje(getString(R.string.gestej_sin_workouts))
                    } else {
                        // Mostramos ya los ejercicios del primer workout
                        workoutActual = workouts[0]
                        cargarEjercicios()
                    }
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    private fun verEjercicios() {
        val posicion = binding.spinnerWorkouts.selectedItemPosition
        if (posicion < 0 || posicion >= listaWorkouts.size) {
            mostrarMensaje(getString(R.string.gestej_selecciona_workout))
        } else {
            workoutActual = listaWorkouts[posicion]
            cargarEjercicios()
        }
    }

    private fun cargarEjercicios() {
        val workout = workoutActual
        if (workout != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val ejercicios = db.getEjercicioDao().getByWorkout(workout.id)

                    launch(Dispatchers.Main) {
                        listaEjercicios = ejercicios
                        binding.tvListaTitulo.text = getString(R.string.gestej_lista, workout.nombre)

                        // Texto de cada fila: "1. Flexiones · Pecho · 5 min"
                        val nombres = mutableListOf<String>()
                        for ((_, _, nombre, tipo, _, tiempoEstimado, orden) in ejercicios) {
                            nombres.add(getString(R.string.gestej_item_ejercicio,
                                orden,
                                nombre,
                                tipo,
                                tiempoEstimado
                            ))
                        }
                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, nombres)
                        binding.lvEjercicios.adapter = adapter

                        if (ejercicios.isEmpty()) {
                            mostrarMensaje(getString(R.string.gestej_sin_ejercicios))
                        }
                        limpiarCampos()
                    }
                } catch (_: Exception) {
                    launch(Dispatchers.Main) {
                        mostrarMensaje(getString(R.string.gestej_error_bd))
                    }
                }
            }
        }
    }


    private fun leerFormulario(id: Long, workoutId: Long): Ejercicio? {
        val nombre = binding.txtNombre.text.toString().trim()
        val tipo = binding.txtTipo.text.toString().trim()
        val textoDescripcion = binding.txtDescripcion.text.toString().trim()
        val tiempo = binding.txtTiempo.text.toString().toIntOrNull()
        val orden = binding.txtOrden.text.toString().toIntOrNull()

        if (nombre.isEmpty() || tipo.isEmpty() || tiempo == null || tiempo <= 0 || orden == null || orden <= 0) {
            mostrarMensaje(getString(R.string.gestej_error_campos))
            return null
        }

        var descripcion: String? = null
        if (textoDescripcion.isNotEmpty()) {
            descripcion = textoDescripcion
        }

        return Ejercicio(
            id = id,
            workoutId = workoutId,
            nombre = nombre,
            tipo = tipo,
            descripcion = descripcion,
            tiempoEstimado = tiempo,
            orden = orden
        )
    }


    private fun anadirEjercicio() {
        val workout = workoutActual
        if (workout == null) {
            mostrarMensaje(getString(R.string.gestej_selecciona_workout))
        } else {
            // id = 0 -> ROOM genera el id nuevo (autoGenerate)
            val ejercicio = leerFormulario(0, workout.id)
            if (ejercicio != null) {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        db.getEjercicioDao().insert(ejercicio)
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_anadido))
                            cargarEjercicios()
                        }
                    } catch (_: Exception) {
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_error_bd))
                        }
                    }
                }
            }
        }
    }

    private fun modificarEjercicio() {
        val original = ejercicioSeleccionado
        if (original == null) {
            mostrarMensaje(getString(R.string.gestej_selecciona_ejercicio))
        } else {
            // Mismo id -> ROOM sabe qué fila tiene que cambiar
            val ejercicio = leerFormulario(original.id, original.workoutId)
            if (ejercicio != null) {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        db.getEjercicioDao().update(ejercicio)
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_modificado))
                            cargarEjercicios()
                        }
                    } catch (_: Exception) {
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_error_bd))
                        }
                    }
                }
            }
        }
    }

    private fun eliminarEjercicio() {
        val ejercicio = ejercicioSeleccionado
        if (ejercicio == null) {
            mostrarMensaje(getString(R.string.gestej_selecciona_ejercicio))
        } else {
            // AlertDialog confirmar antes de borrar
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.gestej_borrar_titulo))
                .setMessage(getString(R.string.gestej_borrar_mensaje))
                .setPositiveButton(getString(R.string.gestej_si)) { _, _ ->
                    lifecycleScope.launch(Dispatchers.IO) {
                        try {
                            db.getEjercicioDao().delete(ejercicio)
                            launch(Dispatchers.Main) {
                                mostrarMensaje(getString(R.string.gestej_eliminado))
                                cargarEjercicios()
                            }
                        } catch (_: Exception) {
                            launch(Dispatchers.Main) {
                                mostrarMensaje(getString(R.string.gestej_error_bd))
                            }
                        }
                    }
                }
                .setNegativeButton(getString(R.string.gestej_cancelar), null)
                .show()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun limpiarCampos() {
        ejercicioSeleccionado = null
        binding.txtNombre.setText("")
        binding.txtTipo.setText("")
        binding.txtDescripcion.setText("")
        binding.txtTiempo.setText("")
        // Proponemos el siguiente número de la serie (si hay 4 ejercicios -> 5)
        binding.txtOrden.setText((listaEjercicios.size + 1).toString())
    }


    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }
}