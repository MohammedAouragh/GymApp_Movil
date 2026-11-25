package es.elorrieta.gymapp.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.bd.entidades.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Entrenador › Gestionar Ejercicios: CRUD de la tabla t_ejercicios
class GestionEjerciciosFragment : Fragment() {

    // Vistas que usamos en varios metodos
    private lateinit var txtNivelCabecera: TextView
    private lateinit var spinnerWorkouts: Spinner
    private lateinit var tvListaTitulo: TextView
    private lateinit var lvEjercicios: ListView
    private lateinit var txtNombre: EditText
    private lateinit var txtTipo: EditText
    private lateinit var txtDescripcion: EditText
    private lateinit var txtTiempo: EditText
    private lateinit var txtOrden: EditText

    private lateinit var db: GymDatabase

    // Datos leidos de ROOM
    private var listaWorkouts = listOf<Workout>()
    private var listaEjercicios = listOf<Ejercicio>()
    private var workoutActual: Workout? = null
    private var ejercicioSeleccionado: Ejercicio? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflamos el layout
        val view = inflater.inflate(R.layout.fragment_gestion_ejercicios, container, false)

        // Buscamos las vistas
        txtNivelCabecera = view.findViewById(R.id.txtNivelCabecera)
        spinnerWorkouts = view.findViewById(R.id.spinnerWorkouts)
        tvListaTitulo = view.findViewById(R.id.tvListaTitulo)
        lvEjercicios = view.findViewById(R.id.lvEjercicios)
        txtNombre = view.findViewById(R.id.txtNombre)
        txtTipo = view.findViewById(R.id.txtTipo)
        txtDescripcion = view.findViewById(R.id.txtDescripcion)
        txtTiempo = view.findViewById(R.id.txtTiempo)
        txtOrden = view.findViewById(R.id.txtOrden)

        val txtTituloCabecera = view.findViewById<TextView>(R.id.txtTituloCabecera)
        val btnPerfil = view.findViewById<ImageButton>(R.id.btnPerfil)
        val btnVerEjercicios = view.findViewById<Button>(R.id.btnVerEjercicios)
        val btnAnadir = view.findViewById<Button>(R.id.btnAnadir)
        val btnModificar = view.findViewById<Button>(R.id.btnModificar)
        val btnEliminar = view.findViewById<Button>(R.id.btnEliminar)
        val btnLimpiar = view.findViewById<Button>(R.id.btnLimpiar)
        val btnRegresar = view.findViewById<ImageButton>(R.id.btnRegresar)

        // Base de datos (Singleton)
        db = GymDatabase(requireContext())

        // CABECERA: nombre de la pantalla y nivel del usuario
        txtTituloCabecera.text = getString(R.string.gestej_titulo)
        cargarNivelUsuario()

        // Botones
        btnVerEjercicios.setOnClickListener { verEjercicios() }
        btnAnadir.setOnClickListener { anadirEjercicio() }
        btnModificar.setOnClickListener { modificarEjercicio() }
        btnEliminar.setOnClickListener { eliminarEjercicio() }
        btnLimpiar.setOnClickListener { limpiarCampos() }
        btnRegresar.setOnClickListener {
            findNavController().popBackStack()
        }
        btnPerfil.setOnClickListener {
            findNavController().navigate(
                GestionEjerciciosFragmentDirections.actionGestionEjerciciosFragmentToPerfilFragment()
            )
        }

        // Pulsar un ejercicio de la lista -> sus datos pasan al formulario
        lvEjercicios.setOnItemClickListener { _, _, position, _ ->
            val ejercicio = listaEjercicios[position]
            ejercicioSeleccionado = ejercicio
            txtNombre.setText(ejercicio.nombre)
            txtTipo.setText(ejercicio.tipo)
            txtDescripcion.setText(ejercicio.descripcion)
            txtTiempo.setText(ejercicio.tiempoEstimado.toString())
            txtOrden.setText(ejercicio.orden.toString())
        }

        //Al entrar: cargamos los workouts en el Spinner
        cargarWorkouts()

        return view
    }

    // ==================== CABECERA ====================

    // Nivel del usuario de la sesion (su id lo guardo el Login en SharedPreferences)
    private fun cargarNivelUsuario() {
        val prefs = requireContext().getSharedPreferences("gymapp_prefs", Context.MODE_PRIVATE)
        val usuarioId = prefs.getLong("usuarioId", -1)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val usuario = db.getUsuarioDao().getById(usuarioId)
                launch(Dispatchers.Main) {
                    if (usuario != null) {
                        txtNivelCabecera.text = getString(R.string.nivel_usuario, usuario.nivel)
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    // Carga TODOS los workouts en el Spinner
    private fun cargarWorkouts() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val workouts = db.getWorkoutDao().getAll()

                launch(Dispatchers.Main) {
                    listaWorkouts = workouts

                    // Texto de cada opcion: "Nivel 1  Cardio suave"
                    val nombres = mutableListOf<String>()
                    for (w in workouts) {
                        nombres.add(getString(R.string.gestej_item_workout, w.nivel, w.nombre))
                    }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, nombres)
                    spinnerWorkouts.adapter = adapter

                    if (workouts.isEmpty()) {
                        mostrarMensaje(getString(R.string.gestej_sin_workouts))
                    } else {
                        // Mostramos ya los ejercicios del primer workout
                        workoutActual = workouts[0]
                        cargarEjercicios()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    // Boton "Ver ejercicios": cambia al workout elegido en el Spinner
    private fun verEjercicios() {
        val posicion = spinnerWorkouts.selectedItemPosition
        if (posicion < 0 || posicion >= listaWorkouts.size) {
            mostrarMensaje(getString(R.string.gestej_selecciona_workout))
        } else {
            workoutActual = listaWorkouts[posicion]
            cargarEjercicios()
        }
    }

    // Carga en la lista los ejercicios del workout actual
    private fun cargarEjercicios() {
        val workout = workoutActual
        if (workout != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val ejercicios = db.getEjercicioDao().getByWorkout(workout.id)

                    launch(Dispatchers.Main) {
                        listaEjercicios = ejercicios
                        tvListaTitulo.text = getString(R.string.gestej_lista, workout.nombre)

                        // Texto de cada fila: "1. Flexiones · Pecho · 5 min"
                        val nombres = mutableListOf<String>()
                        for (e in ejercicios) {
                            nombres.add(getString(R.string.gestej_item_ejercicio, e.orden, e.nombre, e.tipo, e.tiempoEstimado))
                        }
                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, nombres)
                        lvEjercicios.adapter = adapter

                        if (ejercicios.isEmpty()) {
                            mostrarMensaje(getString(R.string.gestej_sin_ejercicios))
                        }
                        limpiarCampos()
                    }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) {
                        mostrarMensaje(getString(R.string.gestej_error_bd))
                    }
                }
            }
        }
    }

    // ==================== VALIDAR FORMULARIO ====================

    // Lee los campos y devuelve un Ejercicio, o null si hay algun error
    private fun leerFormulario(id: Long, workoutId: Long): Ejercicio? {
        val nombre = txtNombre.text.toString().trim()
        val tipo = txtTipo.text.toString().trim()
        val textoDescripcion = txtDescripcion.text.toString().trim()
        val tiempo = txtTiempo.text.toString().toIntOrNull()
        val orden = txtOrden.text.toString().toIntOrNull()

        // Obligatorios: nombre, tipo, tiempo y orden (numeros mayores que 0)
        if (nombre.isEmpty() || tipo.isEmpty() || tiempo == null || tiempo <= 0 || orden == null || orden <= 0) {
            mostrarMensaje(getString(R.string.gestej_error_campos))
            return null
        }

        // La descripcion NO es obligatoria: si esta vacia se guarda null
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

    // ==================== ANADIR EJERCICIO ====================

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
                    } catch (e: Exception) {
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_error_bd))
                        }
                    }
                }
            }
        }
    }

    // ==================== MODIFICAR EJERCICIO ====================
    private fun modificarEjercicio() {
        val original = ejercicioSeleccionado
        if (original == null) {
            mostrarMensaje(getString(R.string.gestej_selecciona_ejercicio))
        } else {
            // Mismo id -> ROOM sabe que fila tiene que cambiar
            val ejercicio = leerFormulario(original.id, original.workoutId)
            if (ejercicio != null) {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        db.getEjercicioDao().update(ejercicio)
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_modificado))
                            cargarEjercicios()
                        }
                    } catch (e: Exception) {
                        launch(Dispatchers.Main) {
                            mostrarMensaje(getString(R.string.gestej_error_bd))
                        }
                    }
                }
            }
        }
    }

    // ==================== ELIMINAR EJERCICIO ====================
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
                        } catch (e: Exception) {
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

    // ==================== LIMPIAR CAMPOS ====================
    private fun limpiarCampos() {
        ejercicioSeleccionado = null
        txtNombre.setText("")
        txtTipo.setText("")
        txtDescripcion.setText("")
        txtTiempo.setText("")
        // Proponemos el siguiente numero de la serie (si hay 4 ejercicios -> 5)
        txtOrden.setText((listaEjercicios.size + 1).toString())
    }

    // ==================== MENSAJES ====================

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }
}