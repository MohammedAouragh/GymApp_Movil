
package es.elorrieta.gymapp.fragments

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.utils.CabeceraHelper

class EntrenadorFragment : Fragment(R.layout.fragment_entrenador) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        CabeceraHelper.configurar(this, view, "Entrenador")

        val btnRegresar = view.findViewById<ImageButton>(R.id.btnRegresar)

        btnRegresar.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}
