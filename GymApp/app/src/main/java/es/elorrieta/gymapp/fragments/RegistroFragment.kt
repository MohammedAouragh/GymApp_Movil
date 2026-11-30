package es.elorrieta.gymapp.fragments

import android.Manifest
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Calendar
import androidx.navigation.fragment.findNavController
import androidx.core.graphics.scale

class RegistroFragment : Fragment() {

    private lateinit var imgPerfil: ImageView
    private lateinit var etLogin: EditText
    private lateinit var etNombre: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmarPassword: EditText
    private lateinit var etFechaNacimiento: EditText
    private lateinit var rgTipo: RadioGroup
    private lateinit var btnRegistrar: Button

    private var foto: ByteArray? = null

    private lateinit var btnVolverLogin: Button

    private val galeria =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                cargarFoto(uri)
            }
        }

    private val camara =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                guardarFoto(bitmap)
            }
        }

    private val permisoCamara =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { permitido ->
            if (permitido) {
                camara.launch(null)
            } else {
                mensaje(getString(R.string.reg_permiso_camara))
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_registro, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imgPerfil = view.findViewById(R.id.imgPerfil)
        imgPerfil.clipToOutline = true
        etLogin = view.findViewById(R.id.etLogin)
        etNombre = view.findViewById(R.id.etNombre)
        etApellidos = view.findViewById(R.id.etApellidos)
        etEmail = view.findViewById(R.id.etEmail)
        etPassword = view.findViewById(R.id.etPassword)
        etConfirmarPassword = view.findViewById(R.id.etConfirmarPassword)
        etFechaNacimiento = view.findViewById(R.id.etFechaNacimiento)
        rgTipo = view.findViewById(R.id.rgTipo)
        btnRegistrar = view.findViewById(R.id.btnRegistrar)
        btnVolverLogin = view.findViewById(R.id.btnVolverLogin)

        imgPerfil.setOnClickListener {
            elegirFoto()
        }

        etFechaNacimiento.setOnClickListener {
            elegirFecha()
        }

        btnRegistrar.setOnClickListener {
            registrar()
        }

        btnVolverLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun elegirFoto() {

        val opciones = arrayOf(
            getString(R.string.reg_camara),
            getString(R.string.reg_galeria)
        )

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.reg_seleccionar_foto)
            .setItems(opciones) { _, opcion ->
                if (opcion == 0) {
                    abrirCamara()
                } else {
                    galeria.launch("image/*")
                }
            }
            .setNegativeButton(R.string.reg_cancelar, null)
            .show()
    }

    private fun abrirCamara() {
        val permiso = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        )

        if (permiso == PackageManager.PERMISSION_GRANTED) {
            camara.launch(null)
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    private fun cargarFoto(uri: Uri) {
        try {
            val entrada = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(entrada)
            entrada?.close()

            if (bitmap != null) {
                guardarFoto(bitmap)
            } else {
                mensaje(getString(R.string.reg_foto_no_abierta))
            }

        } catch (_: Exception) {
            mensaje(getString(R.string.reg_error_cargar_foto))
        }
    }

    private fun guardarFoto(bitmap: Bitmap) {

        btnRegistrar.isEnabled = false
        foto = null
        imgPerfil.setImageBitmap(bitmap)

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val ancho = bitmap.width
            val alto = bitmap.height
            val escala = 512f / maxOf(ancho, alto)

            var imagen = bitmap

            if (escala < 1) {
                val nuevoAncho = (ancho * escala).toInt()
                val nuevoAlto = (alto * escala).toInt()

                imagen = bitmap.scale(nuevoAncho, nuevoAlto)
            }

            val salida = ByteArrayOutputStream()
            val comprimida = imagen.compress(
                Bitmap.CompressFormat.JPEG,
                80,
                salida
            )

            val fotoGuardada = if (comprimida) salida.toByteArray() else null

            launch(Dispatchers.Main) {
                if (fotoGuardada != null) {
                    foto = fotoGuardada
                } else {
                    mensaje(getString(R.string.reg_error_guardar_foto))
                }

                btnRegistrar.isEnabled = true
            }
        }
    }

    private fun elegirFecha() {
        val calendario = Calendar.getInstance()

        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        val dialogo = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val fecha = "%02d/%02d/%04d".format(
                    day,
                    month + 1,
                    year
                )

                etFechaNacimiento.setText(fecha)

            },
            anio - 18,
            mes,
            dia
        )

        dialogo.datePicker.maxDate = System.currentTimeMillis()
        dialogo.show()
    }

    private fun validar(): Boolean {
        val login = etLogin.text.toString().trim()
        val nombre = etNombre.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmar = etConfirmarPassword.text.toString()

        if (login.length < 4) {
            etLogin.error = getString(R.string.reg_login_minimo)
            return false
        }

        if (nombre.isEmpty()) {
            etNombre.error = getString(R.string.reg_nombre_obligatorio)
            return false
        }

        if (apellidos.isEmpty()) {
            etApellidos.error = getString(R.string.reg_apellidos_obligatorios)
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.reg_email_invalido)
            return false
        }

        if (password.length < 8) {
            etPassword.error = getString(R.string.reg_password_minimo)
            return false
        }

        if (password != confirmar) {
            etConfirmarPassword.error = getString(R.string.reg_password_no_coincide)
            return false
        }

        if (etFechaNacimiento.text.toString().isEmpty()) {
            etFechaNacimiento.error = getString(R.string.reg_seleccionar_fecha)
            mensaje(getString(R.string.reg_fecha_obligatoria))
            return false
        }

        if (rgTipo.checkedRadioButtonId == -1) {
            mensaje(getString(R.string.reg_tipo_obligatorio))
            return false
        }

        return true
    }

    private fun registrar() {
        if (!validar()) {
            return
        }

        val login = etLogin.text.toString().trim()
        val password = etPassword.text.toString()
        val nombre = etNombre.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val fecha = etFechaNacimiento.text.toString()

        var tipo = "cliente"

        if (rgTipo.checkedRadioButtonId == R.id.rbEntrenador) {
            tipo = "entrenador"
        }

        val usuario = Usuario(
            login = login,
            pass = password,
            nombre = nombre,
            apellidos = apellidos,
            email = email,
            fechaNacimiento = fecha,
            tipo = tipo,
            foto = foto
        )

        val db = GymDatabase(requireContext())
        val dao = db.getUsuarioDao()

        btnRegistrar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            var registrado = false
            var existe = false
            var emailExiste = false

            try {
                val usuarioExistente = dao.getByLogin(login)
                val usuarioConEmail = dao.getByEmail(email)

                if (usuarioExistente != null) {
                    existe = true
                } else if (usuarioConEmail != null) {
                    emailExiste = true
                } else {
                    dao.insert(usuario)
                    registrado = true
                }

            } catch (_: Exception) {
                registrado = false
            }

            withContext(Dispatchers.Main) {
                if (existe) {
                    etLogin.error = getString(R.string.reg_usuario_existe)
                    mensaje(getString(R.string.reg_login_existe))

                } else if (emailExiste) {
                    etEmail.error = getString(R.string.reg_email_existe)
                    mensaje(getString(R.string.reg_otro_email))

                } else if (registrado) {
                    mensaje(getString(R.string.reg_registro_correcto))

                } else {
                    mensaje(getString(R.string.reg_error_usuario))
                }

                btnRegistrar.isEnabled = true
            }
        }
    }

    private fun mensaje(texto: String) {
        Toast.makeText(requireContext(), texto, Toast.LENGTH_SHORT).show()
    }
}