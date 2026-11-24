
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

        CabeceraHelper.configurar(this, view, "Gestionar Workouts")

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

            listaWorkouts = withContext(Dispatchers.IO) {
                db.getWorkoutDao().getAll()
            }

            val nombres = mutableListOf<String>()

            nombres.add("Seleccionar Workout")

            for (workout in listaWorkouts) {
                nombres.add(workout.nombre)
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

    // ==================== SELECCIONAR WORKOUT ====================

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

    // ==================== CREATE ====================

    private fun anadirWorkout() {

        val nombre = binding.txtNombre.text.toString().trim()
        val nivel = binding.txtNivel.text.toString().toIntOrNull()
        val video = binding.txtVideo.text.toString().trim()

        if (nombre.isEmpty() || nivel == null || nivel < 0) {

            mostrarMensaje("Introduce un nombre y un nivel válido")
            return
        }

        val workout = Workout(
            nombre = nombre,
            nivel = nivel,
            video = video.ifEmpty { null }
        )

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                db.getWorkoutDao().insert(workout)
            }

            mostrarMensaje("Workout añadido")
            cargarWorkouts()
        }
    }

    // ==================== UPDATE ====================

    private fun modificarWorkout() {

        val posicion = binding.spinnerWorkouts.selectedItemPosition

        if (posicion <= 0 || posicion > listaWorkouts.size) {
            mostrarMensaje("Selecciona un Workout")
            return
        }

        val nombre = binding.txtNombre.text.toString().trim()
        val nivel = binding.txtNivel.text.toString().toIntOrNull()
        val video = binding.txtVideo.text.toString().trim()

        if (nombre.isEmpty() || nivel == null || nivel < 0) {

            mostrarMensaje("Introduce un nombre y un nivel válido")
            return
        }

        val workout = Workout(
            id = listaWorkouts[posicion - 1].id,
            nombre = nombre,
            nivel = nivel,
            video = video.ifEmpty { null }
        )

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                db.getWorkoutDao().update(workout)
            }

            mostrarMensaje("Workout modificado")
            cargarWorkouts()
        }
    }

    // ==================== DELETE ====================

    private fun eliminarWorkout() {

        val posicion = binding.spinnerWorkouts.selectedItemPosition

        if (posicion <= 0 || posicion > listaWorkouts.size) {
            mostrarMensaje("Selecciona un Workout")
            return
        }

        val workout = listaWorkouts[posicion - 1]

        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Workout")
            .setMessage("¿Está seguro de que desea borrar?")
            .setPositiveButton("Sí") { _, _ ->

                viewLifecycleOwner.lifecycleScope.launch {

                    withContext(Dispatchers.IO) {
                        db.getWorkoutDao().delete(workout)
                    }

                    mostrarMensaje("Workout eliminado")
                    cargarWorkouts()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // ==================== LIMPIAR CAMPOS ====================

    private fun limpiarCampos() {

        binding.spinnerWorkouts.setSelection(0)

        binding.txtNombre.setText("")
        binding.txtNivel.setText("")
        binding.txtVideo.setText("")
    }

    // ==================== MENSAJES ====================

    private fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            requireContext(),
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }
}
