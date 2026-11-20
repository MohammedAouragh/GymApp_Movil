package es.elorrieta.gymapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import es.elorrieta.gymapp.R

// Pantalla 2 - Login
class LoginFragment : Fragment() {

    // onCreateView: Android lo llama para crear la vista del Fragment (UD2.6)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 1. "Inflamos" el layout: convertimos el XML en vistas reales
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        // 2. Buscamos las vistas que vamos a usar (con view.findViewById)
        val etLogin = view.findViewById<EditText>(R.id.etLogin)
        val etPass = view.findViewById<EditText>(R.id.etPass)
        val rbEntrenador = view.findViewById<RadioButton>(R.id.rbEntrenador)
        val cbRecordar = view.findViewById<CheckBox>(R.id.cbRecordar)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnIrRegistro = view.findViewById<Button>(R.id.btnIrRegistro)

        // 3. Aquí irá el código de los botones (pasos 4, 5 y 6)

        // 4. Devolvemos la vista para que Android la muestre
        return view
    }
}