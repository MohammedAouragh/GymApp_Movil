package es.elorrieta.gymapp.fragments

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R


class LogoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // "Inflamos" el layout del Fragment (UD2.6)
        val view = inflater.inflate(R.layout.fragment_logo, container, false)

        // Buscamos las vistas con findViewById (como en los temas)
        val imgLogo = view.findViewById<ImageView>(R.id.imgLogo)
        val txtNombre = view.findViewById<TextView>(R.id.txtNombre)
        val txtEslogan = view.findViewById<TextView>(R.id.txtEslogan)


        imgLogo.alpha = 0f
        imgLogo.scaleX = 0.5f
        imgLogo.scaleY = 0.5f

        txtNombre.alpha = 0f
        txtNombre.translationY = 50f

        txtEslogan.alpha = 0f


        val aparecer = ObjectAnimator.ofFloat(
            imgLogo, "alpha", 0f, 1f
        )

        val crecerX = ObjectAnimator.ofFloat(
            imgLogo, "scaleX", 0.5f, 1f
        )

        val crecerY = ObjectAnimator.ofFloat(
            imgLogo, "scaleY", 0.5f, 1f
        )

        val animacionLogo = AnimatorSet()
        animacionLogo.playTogether(aparecer, crecerX, crecerY)
        animacionLogo.duration = 1000
        animacionLogo.interpolator = AccelerateDecelerateInterpolator()

        val aparecerNombre = ObjectAnimator.ofFloat(
            txtNombre, "alpha", 0f, 1f
        )

        val subirNombre = ObjectAnimator.ofFloat(
            txtNombre, "translationY", 50f, 0f
        )

        val animacionNombre = AnimatorSet()
        animacionNombre.playTogether(aparecerNombre, subirNombre)
        animacionNombre.duration = 600

        val animacionEslogan = ObjectAnimator.ofFloat(
            txtEslogan, "alpha", 0f, 1f
        )

        animacionEslogan.duration = 500

        val animacionCompleta = AnimatorSet()

        animacionCompleta.playSequentially(
            animacionLogo,
            animacionNombre,
            animacionEslogan
        )

        animacionCompleta.addListener(object : AnimatorListenerAdapter() {

            override fun onAnimationEnd(animation: Animator) {
                // isAdded = el Fragment sigue en pantalla (si el usuario sale antes, no navegamos)
                if (isAdded) {
                    findNavController().navigate(
                        LogoFragmentDirections.actionLogoFragmentToLoginFragment()
                    )
                }
            }
        })

        animacionCompleta.start()
        return view
    }
}