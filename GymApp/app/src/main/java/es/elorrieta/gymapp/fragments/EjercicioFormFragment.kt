package es.elorrieta.gymapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Ejercicio
import es.elorrieta.gymapp.databinding.FragmentEjercicioFormBinding
import es.elorrieta.gymapp.utils.CabeceraHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import es.elorrieta.gymapp.utils.TraductorEjercicios

// Formulario de ejercicio  la misma pantalla sirve para CREAR y para EDITAR
class EjercicioFormFragment : Fragment() {

    private lateinit var binding: FragmentEjercicioFormBinding
    private lateinit var db: GymDatabase

    // Datos que llegan de la lista con Safe Args
    private var ejercicioId = 0L
    private var workoutId = 0L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEjercicioFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        // Recibir los datos de la pantalla anterior (Safe Args)
        val args = EjercicioFormFragmentArgs.fromBundle(requireArguments())
        ejercicioId = args.ejercicioId
        workoutId = args.workoutId

        // Cabecera comun (titulo "Ejercicio", nivel y foto del usuario)
        CabeceraHelper.configurar(this, view, getString(R.string.gestej_titulo_form))

        // Titulo: "Nuevo ejercicio" o "Editar ejercicio"
        if (ejercicioId == 0L) {
            binding.tvTituloForm.text = getString(R.string.gestej_titulo_nuevo)
        } else {
            binding.tvTituloForm.text = getString(R.string.gestej_titulo_editar)
        }

        cargarDatos()

        binding.btnGuardar.setOnClickListener { guardar() }

        // Cancelar: volver a la lista sin guardar nada
        binding.btnCancelar.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.cabecera.btnPerfil.setOnClickListener {
            findNavController().navigate(
                EjercicioFormFragmentDirections.actionEjercicioFormFragmentToPerfilFragment()
            )
        }
    }

    // Lee de ROOM el nombre del workout y, si es "editar", el ejercicio
    private fun cargarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val workout = db.getWorkoutDao().getById(workoutId)

                // Para un ejercicio nuevo proponemos el siguiente numero de la serie
                val siguienteOrden = db.getEjercicioDao().contarDeWorkout(workoutId) + 1

                // Si es editar, leemos el ejercicio; si es nuevo, no hay nada que leer
                val ejercicio = if (ejercicioId != 0L) {
                    db.getEjercicioDao().getById(ejercicioId)
                } else {
                    null
                }

                launch(Dispatchers.Main) {
                    if (workout != null) {
                        binding.tvWorkoutForm.text = getString(
                            R.string.gestej_workout_de,
                            TraductorEjercicios.traducirWorkout(requireContext(), workout.nombre)
                        )
                    }

                    if (ejercicioId == 0L) {
                        // Nuevo: formulario vacio con el orden propuesto
                        binding.txtOrden.setText(siguienteOrden.toString())
                    } else if (ejercicio != null) {
                        // Editar: rellenamos el formulario con los datos actuales
                        binding.txtNombre.setText(ejercicio.nombre)
                        binding.txtTipo.setText(ejercicio.tipo)
                        binding.txtDescripcion.setText(ejercicio.descripcion)
                        binding.txtTiempo.setText(ejercicio.tiempoEstimado.toString())
                        binding.txtOrden.setText(ejercicio.orden.toString())
                    } else {
                        // El ejercicio ya no existe en ROOM: avisamos y volvemos a la lista
                        mostrarMensaje(getString(R.string.gestej_error_bd))
                        findNavController().navigateUp()
                    }
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                }
            }
        }
    }

    // Guardar: INSERT si es nuevo, UPDATE si es editar
    private fun guardar() {
        val nombre = binding.txtNombre.text.toString().trim()
        val tipo = binding.txtTipo.text.toString().trim()
        val textoDescripcion = binding.txtDescripcion.text.toString().trim()
        val tiempo = binding.txtTiempo.text.toString().toIntOrNull()
        val orden = binding.txtOrden.text.toString().toIntOrNull()

        // Obligatorios: nombre, tipo, tiempo y orden (numeros mayores que 0)
        if (nombre.isEmpty() || tipo.isEmpty() || tiempo == null || tiempo <= 0 || orden == null || orden <= 0) {
            mostrarMensaje(getString(R.string.gestej_error_campos))
            return
        }

        // La descripcion NO es obligatoria: si esta vacia se guarda null
        var descripcion: String? = null
        if (textoDescripcion.isNotEmpty()) {
            descripcion = textoDescripcion
        }

        val ejercicio = Ejercicio(
            id = ejercicioId,
            workoutId = workoutId,
            nombre = nombre,
            tipo = tipo,
            descripcion = descripcion,
            tiempoEstimado = tiempo,
            orden = orden
        )

        // Desactivamos el boton para no guardar dos veces
        binding.btnGuardar.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                if (ejercicioId == 0L) {
                    db.getEjercicioDao().insert(ejercicio)
                } else {
                    db.getEjercicioDao().update(ejercicio)
                }

                launch(Dispatchers.Main) {
                    if (ejercicioId == 0L) {
                        mostrarMensaje(getString(R.string.gestej_anadido))
                    } else {
                        mostrarMensaje(getString(R.string.gestej_modificado))
                    }
                    findNavController().navigateUp()   // volver a la lista
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    mostrarMensaje(getString(R.string.gestej_error_bd))
                    binding.btnGuardar.isEnabled = true
                }
            }
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }
}