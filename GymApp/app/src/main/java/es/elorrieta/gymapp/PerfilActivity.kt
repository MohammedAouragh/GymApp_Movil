
package es.elorrieta.gymapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.bd.GymDatabase
import es.elorrieta.gymapp.bd.entidades.Usuario
import es.elorrieta.gymapp.databinding.ActivityPerfilBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class PerfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPerfilBinding
    private lateinit var db: GymDatabase
    private var usuarioActual: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = GymDatabase(this)

        cargarUsuario()
        gestionarButtones()
    }
    private fun guardarFoto(foto: Bitmap) {

        val usuario = usuarioActual

        if (usuario != null) {

            val stream = ByteArrayOutputStream()
            foto.compress(Bitmap.CompressFormat.JPEG, 80, stream)

            usuario.foto = stream.toByteArray()

            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    db.getUsuarioDao().update(usuario)
                }

                Toast.makeText(
                    this@PerfilActivity,
                    "Foto guardada",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    // Cargar usuario desde Room
    private fun cargarUsuario() {
        lifecycleScope.launch {

            val usuario = withContext(Dispatchers.IO) {
                db.getUsuarioDao().getAll().firstOrNull()
            }

            if (usuario != null) {
                if (usuario.foto != null) {

                    val bitmap = BitmapFactory.decodeByteArray(
                        usuario.foto, 0, usuario.foto!!.size
                    )
                    binding.imgPerfil.setImageBitmap(bitmap)


                }
                usuarioActual = usuario
                mostrarUsuario(
                    usuario.nombre,
                    usuario.apellidos,
                    usuario.email,
                    usuario.fechaNacimiento
                )
            } else {
                Toast.makeText(
                    this@PerfilActivity,
                    "No hay usuarios",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Mostrar datos en los EditText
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

    // Guardar cambios en Room
    private fun guardarCambios() {

        val usuario = usuarioActual

        if (usuario != null) {

            val nombre = binding.txtNombre.text.toString().trim()
            val apellidos = binding.txtApellidos.text.toString().trim()
            val email = binding.txtEmail.text.toString().trim()
            val fecha = binding.txtFecha.text.toString().trim()
            val pass = binding.txtPassword.text.toString()
            val confirmar = binding.txtConfirmarPassword.text.toString()

            if (nombre.isEmpty() || apellidos.isEmpty() ||
                email.isEmpty() || fecha.isEmpty()) {

                Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show()

            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                Toast.makeText(this, "Email incorrecto", Toast.LENGTH_SHORT).show()

            } else if (pass != confirmar) {

                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()

            } else {

                usuario.nombre = nombre
                usuario.apellidos = apellidos
                usuario.email = email
                usuario.fechaNacimiento = fecha

                if (pass.isNotEmpty()) {
                    usuario.pass = pass
                }

                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        db.getUsuarioDao().update(usuario)
                    }

                    Toast.makeText(
                        this@PerfilActivity,
                        "Cambios guardados",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // Comprobar permiso de cámara
    private fun pedirPermisoCamara() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED) {

            abrirCamara()

        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                100
            )
        }
    }

    // Abrir cámara
    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, 200)
    }

    // Recibir respuesta del permiso
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100) {

            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                abrirCamara()

            } else {
                Toast.makeText(
                    this,
                    "Permiso denegado",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Recibir foto de la cámara
    @SuppressLint("ThreadConstraint")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 200 && resultCode == Activity.RESULT_OK) {

            val foto = data?.extras?.get("data") as? Bitmap

            if (foto != null) {
                binding.imgPerfil.setImageBitmap(foto)
                guardarFoto(foto)
            }
        }
    }

    // Botones
    private fun gestionarButtones() {

        binding.btnGuardar.setOnClickListener {
            guardarCambios()
        }

        binding.imgPerfil.setOnClickListener {
            pedirPermisoCamara()
        }

        binding.btnVolver.setOnClickListener {
            finish()
        }
    }
}
