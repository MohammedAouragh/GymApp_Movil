package es.elorrieta.gymapp.utils

import android.content.Context
import android.graphics.BitmapFactory
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object CabeceraHelper {

    fun configurar(fragment: Fragment, view: View, nombre: String, mostrarFoto: Boolean = true) {

        val cabecera = view.findViewById<View>(R.id.cabecera)

        val titulo = cabecera.findViewById<TextView>(R.id.txtTituloCabecera)
        val nivel = cabecera.findViewById<TextView>(R.id.txtNivelCabecera)
        val btnPerfil = cabecera.findViewById<ImageButton>(R.id.btnPerfil)

        titulo.text = nombre

        val contexto = fragment.requireContext()

        val prefs = contexto.getSharedPreferences(
            "gymapp_prefs", Context.MODE_PRIVATE
        )

        val usuarioId = prefs.getLong("usuarioId", -1L)

        val db = GymDatabase(contexto)

        fragment.viewLifecycleOwner.lifecycleScope.launch {

            val usuario = withContext(Dispatchers.IO) {
                try {
                    db.getUsuarioDao().getById(usuarioId)
                } catch (_: Exception) {
                    null
                }
            }

            if (usuario != null) {
                nivel.text = contexto.getString(R.string.nivel_usuario, usuario.nivel)
            } else {
                nivel.text = contexto.getString(R.string.nivel_no_disponible)
            }

            val foto = usuario?.foto
            if (mostrarFoto && foto != null) {
                val imagen = BitmapFactory.decodeByteArray(foto, 0, foto.size)
                if (imagen != null) {
                    btnPerfil.setBackgroundResource(R.drawable.bg_foto_circular)
                    btnPerfil.clipToOutline = true
                    btnPerfil.scaleType = ImageView.ScaleType.CENTER_CROP
                    btnPerfil.setImageBitmap(imagen)
                }
            }
        }
    }
}