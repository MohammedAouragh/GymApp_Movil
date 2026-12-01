package es.elorrieta.gymapp.fragments
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.ImageButton
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.utils.CabeceraHelper
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Usuario
import es.elorrieta.gymapp.databinding.FragmentPerfilBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import androidx.core.content.edit

class PerfilFragment : Fragment() {

    private lateinit var binding: FragmentPerfilBinding
    private lateinit var db: GymDatabase
    private lateinit var usuarioActual: Usuario
    private var usuarioCargado = false

    private val camara = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val datos = resultado.data
            if (datos != null) {
                val extras = datos.extras
                if (extras != null) {
                    val imagen = extras.get("data")
                    if (imagen is Bitmap) {
                        binding.imgPerfil.setImageBitmap(imagen)
                        guardarFoto(imagen)
                    }
                }
            }
        }
    }

    private val permisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permitido ->
        if (permitido) {
            abrirCamara()
        } else {
            mostrarMensaje(R.string.permiso_denegado)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = GymDatabase(requireContext())
        CabeceraHelper.configurar(this, view, getString(R.string.mi_perfil),mostrarFoto = false)
        cargarUsuario()
        gestionarBotones()
        gestionarTema()
        gestionarIdioma()
    }


    private fun cargarUsuario() {
        val prefs = requireContext().getSharedPreferences("gymapp_prefs", Context.MODE_PRIVATE)
        val usuarioId = prefs.getLong("usuarioId", -1L)

        if (usuarioId == -1L) {
            mostrarMensaje(R.string.no_hay_usuarios)
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Si la consulta falla, el catch devuelve null y la app no se cierra
            val usuario = withContext(Dispatchers.IO) {
                try {
                    db.getUsuarioDao().getById(usuarioId)
                } catch (_: Exception) {
                    null
                }
            }

            if (usuario == null) {
                mostrarMensaje(R.string.no_hay_usuarios)
                return@launch
            }

            usuarioActual = usuario
            usuarioCargado = true
            binding.txtLogin.setText(usuario.login)
            binding.txtNivel.setText(usuario.nivel.toString())
            binding.txtNombre.setText(usuario.nombre)
            binding.txtApellidos.setText(usuario.apellidos)
            binding.txtEmail.setText(usuario.email)
            binding.txtFecha.setText(usuario.fechaNacimiento)

            val foto = usuario.foto
            if (foto != null) {
                val imagen = BitmapFactory.decodeByteArray(foto, 0, foto.size)
                binding.imgPerfil.setImageBitmap(imagen)
            } else {
                mostrarSilueta()
            }
        }
    }

    private fun mostrarSilueta() {
        binding.imgPerfil.setImageResource(android.R.drawable.ic_menu_myplaces)
    }

    private fun guardarCambios() {
        if (!usuarioCargado) {
            mostrarMensaje(R.string.no_hay_usuarios)
            return
        }

        val nombre = binding.txtNombre.text.toString().trim()
        val apellidos = binding.txtApellidos.text.toString().trim()
        val email = binding.txtEmail.text.toString().trim()
        val fecha = binding.txtFecha.text.toString().trim()
        val pass = binding.txtPassword.text.toString()
        val confirmar = binding.txtConfirmarPassword.text.toString()

        if (nombre.isEmpty() || apellidos.isEmpty() || email.isEmpty() || fecha.isEmpty()) {
            mostrarMensaje(R.string.completa_campos)
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mostrarMensaje(R.string.email_incorrecto)
            return
        }
        // Si cambia la contraseña: mínimo 8 caracteres, la misma regla que en el Registro
        if (pass.isNotEmpty() && pass.length < 8) {
            binding.txtPassword.error = getString(R.string.reg_password_minimo)
            return
        }
        if (pass != confirmar) {
            mostrarMensaje(R.string.contrasenas_no_coinciden)
            return
        }

        val usuarioEditado = usuarioActual.copy()
        usuarioEditado.nombre = nombre
        usuarioEditado.apellidos = apellidos
        usuarioEditado.email = email
        usuarioEditado.fechaNacimiento = fecha
        if (pass.isNotEmpty()) {
            usuarioEditado.pass = pass
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // El email no se puede repetir (es único en ROOM): miramos si ya lo tiene OTRO usuario
                val usuarioConEmail = withContext(Dispatchers.IO) {
                    db.getUsuarioDao().getByEmail(email)
                }

                if (usuarioConEmail != null && usuarioConEmail.id != usuarioActual.id) {
                    // Igual que en el Registro: error en el campo y Toast
                    binding.txtEmail.error = getString(R.string.reg_email_existe)
                    mostrarMensaje(R.string.reg_otro_email)
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    db.getUsuarioDao().update(usuarioEditado)
                }
                usuarioActual = usuarioEditado
                binding.txtPassword.setText("")
                binding.txtConfirmarPassword.setText("")
                mostrarMensaje(R.string.cambios_guardados)
            } catch (_: Exception) {
                mostrarMensaje(R.string.error_guardar)
            }
        }
    }

    private fun guardarFoto(foto: Bitmap) {
        if (!usuarioCargado) return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    val stream = ByteArrayOutputStream()
                    foto.compress(Bitmap.CompressFormat.JPEG, 80, stream)
                    stream.toByteArray()
                }
                val usuarioEditado = usuarioActual.copy()
                usuarioEditado.foto = bytes
                withContext(Dispatchers.IO) {
                    db.getUsuarioDao().update(usuarioEditado)
                }
                usuarioActual = usuarioEditado
                mostrarMensaje(R.string.foto_guardada)
            } catch (_: Exception) {
                mostrarMensaje(R.string.error_foto)
            }
        }
    }

    private fun borrarFoto() {
        if (!usuarioCargado) return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val usuarioEditado = usuarioActual.copy()
                usuarioEditado.foto = null
                withContext(Dispatchers.IO) {
                    db.getUsuarioDao().update(usuarioEditado)
                }
                usuarioActual = usuarioEditado
                mostrarSilueta()
                mostrarMensaje(R.string.foto_borrada)
            } catch (_: Exception) {
                mostrarMensaje(R.string.error_foto)
            }
        }
    }

    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            camara.launch(intent)
        } catch (_: Exception) {
            mostrarMensaje(R.string.error_camara)
        }
    }

    private fun pedirPermisoCamara() {
        val permiso = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.CAMERA
        )
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            abrirCamara()
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    private fun mostrarMensaje(mensaje: Int) {
        Toast.makeText(requireContext(), getString(mensaje), Toast.LENGTH_SHORT).show()
    }

    private fun gestionarBotones() {
        binding.btnGuardar.setOnClickListener { guardarCambios() }
        binding.btnFoto.setOnClickListener { pedirPermisoCamara() }
        binding.btnBorrarFoto.setOnClickListener { borrarFoto() }
        val btnVolver = binding.root.findViewById<ImageButton>(R.id.btnPerfil)
        btnVolver.setImageResource(R.drawable.back)
        btnVolver.contentDescription = getString(R.string.volver)
        btnVolver.setOnClickListener { findNavController().navigateUp() }
    }

    private fun gestionarTema() {
        val prefs = requireContext().getSharedPreferences("gymapp_prefs", Context.MODE_PRIVATE)
        val oscuro = prefs.getBoolean("temaOscuro", false)

        if (oscuro) {
            binding.rbOscuro.isChecked = true
        } else {
            binding.rbClaro.isChecked = true
        }

        binding.rgTema.setOnCheckedChangeListener { _, id ->
            if (id == R.id.rbOscuro) {
                prefs.edit {
                    putBoolean("temaOscuro", true)
                }
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else if (id == R.id.rbClaro) {
                prefs.edit {
                    putBoolean("temaOscuro", false)
                }
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }

    private fun gestionarIdioma() {
        val prefs = requireContext().getSharedPreferences("gymapp_prefs", Context.MODE_PRIVATE)
        val idioma = prefs.getString("idioma", "es")

        when (idioma) {
            "en" -> {
                binding.rbEnglish.isChecked = true
            }
            "ar" -> {
                binding.rbArabe.isChecked = true
            }
            else -> {
                binding.rbCastellano.isChecked = true
            }
        }

        binding.rgIdioma.setOnCheckedChangeListener { _, id ->
            var nuevoIdioma = "es"
            if (id == R.id.rbEnglish) {
                nuevoIdioma = "en"
            } else if (id == R.id.rbArabe) {
                nuevoIdioma = "ar"
            }

            if (idioma != nuevoIdioma) {
                prefs.edit {
                    putString("idioma", nuevoIdioma)
                }
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(nuevoIdioma)
                )
            }
        }
    }
}