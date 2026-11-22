
package es.elorrieta.gymapp.fragments

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Usuario
import es.elorrieta.gymapp.databinding.FragmentPerfilBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: GymDatabase
    private var usuarioActual: Usuario? = null

    // Abrir galería
    private val galeria =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) cargarFoto(uri)
        }

    // Abrir cámara
    private val camara =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) guardarFoto(bitmap)
        }

    // Permiso de cámara
    private val permisoCamara =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permitido ->
            if (permitido) {
                camara.launch(null)
            } else {
                mensaje("Permiso denegado")
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        db = GymDatabase(requireContext())

        // Mostrar foto circular
        binding.imgPerfil.clipToOutline = true

        cargarUsuario()
        gestionarBotones()
    }

    // Cargar usuario que ha iniciado sesión
    private fun cargarUsuario() {

        val prefs = requireContext().getSharedPreferences(
            "gymapp_prefs",
            Context.MODE_PRIVATE
        )

        val usuarioId = prefs.getLong("usuarioId", -1L)

        if (usuarioId == -1L) {
            mensaje("No hay sesión iniciada")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            val usuario = withContext(Dispatchers.IO) {
                db.getUsuarioDao().getById(usuarioId)
            }

            if (usuario != null) {
                usuarioActual = usuario

                mostrarUsuario(
                    usuario.nombre,
                    usuario.apellidos,
                    usuario.email,
                    usuario.fechaNacimiento
                )

                val foto = usuario.foto

                if (foto != null) {
                    val bitmap = BitmapFactory.decodeByteArray(
                        foto, 0, foto.size
                    )
                    binding.imgPerfil.setImageBitmap(bitmap)
                }

            } else {
                mensaje("Usuario no encontrado")
            }
        }
    }

    // Mostrar datos
    private fun mostrarUsuario(
        nombre: String,
        apellidos: String,
        email: String,
        fecha: String
    ) {
        binding.txtNombre.setText(nombre)
        binding.txtApellidos.setText(apellidos)
        binding.txtEmail.setText(email)
        binding.txtFecha.setText(fecha)
    }

    // Seleccionar cámara o galería
    private fun elegirFoto() {

        val opciones = arrayOf("Cámara", "Galería")

        AlertDialog.Builder(requireContext())
            .setTitle("Seleccionar foto")
            .setItems(opciones) { _, opcion ->
                if (opcion == 0) {
                    abrirCamara()
                } else {
                    galeria.launch("image/*")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Comprobar permiso
    private fun abrirCamara() {

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            camara.launch(null)
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    // Leer foto de galería
    private fun cargarFoto(uri: Uri) {

        viewLifecycleOwner.lifecycleScope.launch {

            val bitmap = withContext(Dispatchers.IO) {
                try {
                    requireContext().contentResolver
                        .openInputStream(uri)?.use {
                            BitmapFactory.decodeStream(it)
                        }
                } catch (_: Exception) {
                    null
                }
            }

            if (bitmap != null) {
                guardarFoto(bitmap)
            } else {
                mensaje("Error al cargar foto")
            }
        }
    }

    // Guardar foto en Room
    private fun guardarFoto(foto: Bitmap) {

        val usuario = usuarioActual ?: return

        binding.btnGuardar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            val guardada = withContext(Dispatchers.IO) {
                try {
                    val stream = ByteArrayOutputStream()

                    // Reducir tamaño de imagen
                    val ancho = foto.width
                    val alto = foto.height
                    val escala = minOf(
                        1f,
                        512f / maxOf(ancho, alto)
                    )

                    val reducida = foto.scale(
                        (ancho * escala).toInt().coerceAtLeast(1),
                        (alto * escala).toInt().coerceAtLeast(1)
                    )

                    reducida.compress(
                        Bitmap.CompressFormat.JPEG,
                        80,
                        stream
                    )

                    val nuevaFoto = stream.toByteArray()

                    // Actualizar foto en la base de datos
                    val usuarioActualizado = usuario.copy(
                        foto = nuevaFoto
                    )

                    db.getUsuarioDao().update(usuarioActualizado)

                    usuarioActual = usuarioActualizado

                    true

                } catch (_: Exception) {
                    false
                }
            }

            if (guardada) {
                binding.imgPerfil.setImageBitmap(foto)
                mensaje("Foto guardada")
            } else {
                mensaje("Error al guardar foto")
            }

            binding.btnGuardar.isEnabled = true
        }
    }

    // Guardar cambios
    private fun guardarCambios() {

        val usuario = usuarioActual ?: return

        val nombre = binding.txtNombre.text.toString().trim()
        val apellidos = binding.txtApellidos.text.toString().trim()
        val email = binding.txtEmail.text.toString().trim()
        val fecha = binding.txtFecha.text.toString().trim()
        val pass = binding.txtPassword.text.toString()
        val confirmar = binding.txtConfirmarPassword.text.toString()

        if (nombre.isEmpty() ||
            apellidos.isEmpty() ||
            email.isEmpty() ||
            fecha.isEmpty()
        ) {
            mensaje("Completa los campos")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.txtEmail.error = "Email incorrecto"
            return
        }

        if (pass != confirmar) {
            binding.txtConfirmarPassword.error =
                "Las contraseñas no coinciden"
            return
        }

        if (pass.isNotEmpty() && pass.length < 8) {
            binding.txtPassword.error = "Mínimo 8 caracteres"
            return
        }

        binding.btnGuardar.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            val resultado = withContext(Dispatchers.IO) {
                try {
                    val existente =
                        db.getUsuarioDao().getByEmail(email)

                    if (existente != null &&
                        existente.id != usuario.id
                    ) {
                        "email"
                    } else {

                        val actualizado = usuario.copy(
                            nombre = nombre,
                            apellidos = apellidos,
                            email = email,
                            fechaNacimiento = fecha,
                            pass = pass.ifEmpty {
                                usuario.pass
                            }
                        )

                        db.getUsuarioDao().update(actualizado)
                        usuarioActual = actualizado

                        "ok"
                    }

                } catch (_: Exception) {
                    "error"
                }
            }

            when (resultado) {
                "ok" -> {
                    mensaje("Cambios guardados")
                    binding.txtPassword.text.clear()
                    binding.txtConfirmarPassword.text.clear()
                }

                "email" -> {
                    binding.txtEmail.error =
                        "Este email ya está registrado"
                }

                else -> {
                    mensaje("Error al guardar cambios")
                }
            }

            binding.btnGuardar.isEnabled = true
        }
    }

    // Botones
    private fun gestionarBotones() {

        binding.btnGuardar.setOnClickListener {
            guardarCambios()
        }

        binding.imgPerfil.setOnClickListener {
            elegirFoto()
        }

        binding.btnVolver.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun mensaje(texto: String) {
        Toast.makeText(
            requireContext(),
            texto,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
