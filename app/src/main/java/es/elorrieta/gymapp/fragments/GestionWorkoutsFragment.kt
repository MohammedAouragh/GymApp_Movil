package es.elorrieta.gymapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Workout
import es.elorrieta.gymapp.databinding.FragmentGestionWorkoutsBinding

import es.elorrieta.gymapp.utils.CabeceraHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GestionWorkoutsFragment : Fragment() {

    private lateinit var binding: FragmentGestionWorkoutsBinding
    private lateinit var db: GymDatabase
    private var listaWorkouts = listOf<Workout>()

    // ==================== VIEW BINDING ====================

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentGestionWorkoutsBinding.inflate(
            inflater, container, false
        )

        return binding.root
    }

    // ==================== INICIALIZACIÓN ====================

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        CabeceraHelper.configurar(this, view, getString(R.string.gestionar_workouts))

        seleccionarWorkout()
        cargarWorkouts()
        gestionarBotones()
    }

    // ==================== BOTONES ====================

    private fun gestionarBotones() {

        binding.btnAnadir.setOnClickListener {
            anadirWorkout()
        }

        binding.btnModificar.setOnClickListener {
            modificarWorkout()
        }

        binding.btnEliminar.setOnClickListener {
            eliminarWorkout()
        }

        binding.btnLimpiar.setOnClickListener {
            limpiarCampos()
        }

        binding.btnRegresar.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.cabecera.btnPerfil.setOnClickListener {
            findNavController().navigate(R.id.PerfilFragment)
        }
    }

    // ==================== READ ====================

    private fun cargarWorkouts() {

        viewLifecycleOwner.lifecycleScope.launch {

            // Si la consulta falla, el catch devuelve null y la app no se cierra
            val workouts = withContext(Dispatchers.IO) {
                try {
                    db.getWorkoutDao().getAll()
                } catch (_: Exception) {
                    null
                }
            }

            if (workouts == null) {
                mostrarMensaje(getString(R.string.error_bd))
                return@launch
            }

            listaWorkouts = workouts

            val nombres = mutableListOf<String>()

            nombres.add(getString(R.string.seleccionar_workout))

            for ((_, nombre) in listaWorkouts) {
                nombres.add(nombre)
            }

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                nombres
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            binding.spinnerWorkouts.adapter = adapter

            limpiarCampos()
        }
    }


    private fun seleccionarWorkout() {

        binding.spinnerWorkouts.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    if (position > 0 && position <= listaWorkouts.size) {

                        val workout = listaWorkouts[position - 1]

                        binding.txtNombre.setText(workout.nombre)
                        binding.txtNivel.setText(workout.nivel.toString())
                        binding.txtVideo.setText(workout.video)

                    } else {

                        binding.txtNombre.setText("")
                        binding.txtNivel.setText("")
                        binding.txtVideo.setText("")
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
    }


    private fun anadirWorkout() {

        val nombre = binding.txtNombre.text.toString().trim()
        val nivel = binding.txtNivel.text.toString().toIntOrNull()
        val video = binding.txtVideo.text.toString().trim()

        if (nombre.isEmpty() || nivel == null || nivel < 0) {

            mostrarMensaje(getString(R.string.gestwo_error_campos))
            return
        }

        val workout = Workout(
            nombre = nombre,
            nivel = nivel,
            video = video.ifEmpty { null }
        )

        viewLifecycleOwner.lifecycleScope.launch {

            // correcto = true si se ha guardado; si ROOM falla, el catch devuelve false
            val correcto = withContext(Dispatchers.IO) {
                try {
                    db.getWorkoutDao().insert(workout)
                    true
                } catch (_: Exception) {
                    false
                }
            }

            if (correcto) {
                mostrarMensaje(getString(R.string.gestwo_anadido))
                cargarWorkouts()
            } else {
                mostrarMensaje(getString(R.string.error_bd))
            }
        }
    }


    private fun modificarWorkout() {

        val posicion = binding.spinnerWorkouts.selectedItemPosition

        if (posicion <= 0 || posicion > listaWorkouts.size) {
            mostrarMensaje(getString(R.string.gestwo_selecciona))
            return
        }

        val nombre = binding.txtNombre.text.toString().trim()
        val nivel = binding.txtNivel.text.toString().toIntOrNull()
        val video = binding.txtVideo.text.toString().trim()

        if (nombre.isEmpty() || nivel == null || nivel < 0) {

            mostrarMensaje(getString(R.string.gestwo_error_campos))
            return
        }

        val workout = Workout(
            id = listaWorkouts[posicion - 1].id,
            nombre = nombre,
            nivel = nivel,
            video = video.ifEmpty { null }
        )

        viewLifecycleOwner.lifecycleScope.launch {

            // correcto = true si se ha guardado; si ROOM falla, el catch devuelve false
            val correcto = withContext(Dispatchers.IO) {
                try {
                    db.getWorkoutDao().update(workout)
                    true
                } catch (_: Exception) {
                    false
                }
            }

            if (correcto) {
                mostrarMensaje(getString(R.string.gestwo_modificado))
                cargarWorkouts()
            } else {
                mostrarMensaje(getString(R.string.error_bd))
            }
        }
    }


    private fun eliminarWorkout() {

        val posicion = binding.spinnerWorkouts.selectedItemPosition

        if (posicion <= 0 || posicion > listaWorkouts.size) {
            mostrarMensaje(getString(R.string.gestwo_selecciona))
            return
        }

        val workout = listaWorkouts[posicion - 1]

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.gestwo_borrar_titulo)
            .setMessage(R.string.gestej_borrar_mensaje)
            .setPositiveButton(R.string.gestej_si) { _, _ ->

                viewLifecycleOwner.lifecycleScope.launch {

                    // correcto = true si se ha borrado; si ROOM falla, el catch devuelve false
                    val correcto = withContext(Dispatchers.IO) {
                        try {
                            db.getWorkoutDao().delete(workout)
                            true
                        } catch (_: Exception) {
                            false
                        }
                    }

                    if (correcto) {
                        mostrarMensaje(getString(R.string.gestwo_eliminado))
                        cargarWorkouts()
                    } else {
                        mostrarMensaje(getString(R.string.error_bd))
                    }
                }
            }
            .setNegativeButton(R.string.gestej_cancelar, null)
            .show()
    }


    private fun limpiarCampos() {

        binding.spinnerWorkouts.setSelection(0)

        binding.txtNombre.setText("")
        binding.txtNivel.setText("")
        binding.txtVideo.setText("")
    }



    private fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            requireContext(),
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }
}