
package es.elorrieta.gymapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R

// TEMPORAL: solo muestra un texto.
// El compañero que haga esta pantalla la completa.
class WorkoutsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(
            R.layout.fragment_workouts,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val btnPerfil = view.findViewById<Button>(R.id.btnPerfil)

        btnPerfil.setOnClickListener {
            findNavController().navigate(
                R.id.action_workoutsFragment_to_perfilFragment
            )
        }
    }
}
