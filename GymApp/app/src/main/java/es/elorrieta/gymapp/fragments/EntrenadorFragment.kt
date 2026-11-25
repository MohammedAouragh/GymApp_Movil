package es.elorrieta.gymapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.databinding.FragmentEntrenadorBinding
import es.elorrieta.gymapp.utils.CabeceraHelper

class EntrenadorFragment : Fragment() {

    private lateinit var binding: FragmentEntrenadorBinding

    // ==================== VIEW BINDING ====================

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentEntrenadorBinding.inflate(
            inflater, container, false
        )

        return binding.root
    }

    // ==================== INICIALIZACIÓN ====================

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        CabeceraHelper.configurar(this, view, "Entrenador")

        gestionarBotones()
    }

    // ==================== BOTONES ====================

    private fun gestionarBotones() {

        binding.btnWorkouts.setOnClickListener {
            findNavController().navigate(
                R.id.action_entrenadorFragment_to_gestionWorkoutsFragment
            )
        }

        binding.btnRegresar.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.cabecera.btnPerfil.setOnClickListener {
            findNavController().navigate(R.id.PerfilFragment)
        }

        // Boton "Gestionar Ejercicios"
        binding.btnEjercicios.setOnClickListener {
            findNavController().navigate(
                EntrenadorFragmentDirections.actionEntrenadorFragmentToGestionEjerciciosFragment()
            )
        }
    }
}