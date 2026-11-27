package es.elorrieta.gymapp.fragments

import android.content.Context
import android.os.Bundle
import androidx.navigation.fragment.findNavController
import android.view.LayoutInflater
import android.view.SoundEffectConstants
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.core.content.edit

// Pantalla Login
class LoginFragment : Fragment() {

    // onCreateView: Android lo llama para crear la vista del Fragment
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflamos el layout: convertimos el XML en vistas reales
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        // Buscamos las vistas que vamos a usar
        val txtLogin = view.findViewById<EditText>(R.id.etLogin)
        val txtPass = view.findViewById<EditText>(R.id.etPass)
        val rbEntrenador = view.findViewById<RadioButton>(R.id.rbEntrenador)
        val cbRecordar = view.findViewById<CheckBox>(R.id.cbRecordar)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnIrRegistro = view.findViewById<Button>(R.id.btnIrRegistro)

        //SharedPreferences: fichero gymapp_prefs, privado para nuestra App
        val prefs = requireContext().getSharedPreferences("gymapp_prefs", Context.MODE_PRIVATE)

        // REMEMBER ME (leer): si la última vez se marcó "Recordarme", rellenamos los campos
        if (prefs.getBoolean("recordar", false)) {
            cbRecordar.isChecked = true
            txtLogin.setText(prefs.getString("login", ""))
            txtPass.setText(prefs.getString("pass", ""))
            if (prefs.getString("tipo", "cliente") == "entrenador") {
                rbEntrenador.isChecked = true
            }
        }

        // REMEMBER ME (deshabilitar): al desmarcar la casilla, la App olvida el usuario PARA SIEMPRE
        cbRecordar.setOnCheckedChangeListener { _, marcado ->
            if (!marcado) {
                // Vaciamos los campos de la pantalla
                txtLogin.setText("")
                txtPass.setText("")
                // Borramos los datos guardados
                prefs.edit {
                    putBoolean("recordar", false)
                    remove("login")
                    remove("pass")
                    remove("tipo")
                }
            }
        }

        // Botón "Iniciar sesión": comprobar el usuario contra ROOM
        btnLogin.setOnClickListener {
            it.playSoundEffect(SoundEffectConstants.CLICK)

            // Leemos lo que ha escrito el usuario

            val login = txtLogin.text.toString().trim()
            val pass = txtPass.text.toString()

            val tipo = if (rbEntrenador.isChecked) "entrenador" else "cliente"

            // Validación: los campos no pueden estar vacíos
            if (login.isEmpty() || pass.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.login_error_vacio), Toast.LENGTH_SHORT).show()
            } else {
                // Desactivamos el botón para que no se pulse dos veces mientras consultamos
                btnLogin.isEnabled = false

                // Base de datos (Singleton): siempre la misma instancia
                val db = GymDatabase(requireContext())

                // ROOM no se puede usar en el hilo principal: abrimos una corrutina en el hilo IO
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        // SELECT * FROM t_usuarios WHERE login = ? AND pass = ? AND tipo = ?
                        //val usuario = db.getUsuarioDao().login(login, pass, tipo)
                        val usuario = db.getUsuarioDao().loginConEmail(login, pass, tipo)
                        //Para tocar la pantalla (Toast, botones) volvemos al hilo principal
                        launch(Dispatchers.Main) {
                            if (usuario == null) {
                                // No existe ningún usuario con esos datos
                                Toast.makeText(requireContext(), getString(R.string.login_error_credenciales), Toast.LENGTH_SHORT).show()
                                btnLogin.isEnabled = true
                            } else {
                                // LOGIN CORRECTO: guardamos en SharedPreferences
                                prefs.edit {

                                    // SESIÓN: el id del usuario que ha entrado (lo usaran Workouts, Perfil...)
                                    putLong("usuarioId", usuario.id)

                                    // REMEMBER ME (guardar): solo si la casilla esta marcada
                                    if (cbRecordar.isChecked) {
                                        putBoolean("recordar", true)
                                        putString("login", login)
                                        putString("pass", pass)
                                        putString("tipo", tipo)
                                    } else {
                                        putBoolean("recordar", false)
                                        remove("login")
                                        remove("pass")
                                        remove("tipo")
                                    }
                                }   // apply(): guarda en segundo plano

                                // Navegamos a Workouts
                                findNavController().navigate(
                                    LoginFragmentDirections.actionLoginFragmentToWorkoutsFragment()
                                )
                            }
                        }
                    } catch (_: Exception) {
                        // Si falla la base de datos, avisamos al usuario y no se cierra la app
                        launch(Dispatchers.Main) {
                            Toast.makeText(requireContext(), getString(R.string.login_error_bd), Toast.LENGTH_SHORT).show()
                            btnLogin.isEnabled = true
                        }
                    }
                }
            }
        }

        // Botón "Regístrate": ir a la pantalla de Registro
        btnIrRegistro.setOnClickListener {
            findNavController().navigate(
                LoginFragmentDirections.actionLoginFragmentToRegistroFragment()
            )
        }

        //Devolvemos la vista para que Android la muestre
        return view
    }
}