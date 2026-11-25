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
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.R


class LogoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logo, container, false)


        val imgLogo = view.findViewById<ImageView>(R.id.imgLogo)
        val txtNombre = view.findViewById<TextView>(R.id.txtNombre)
        val txtEslogan = view.findViewById<TextView>(R.id.txtEslogan)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBarLogo)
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
        animacionLogo.duration = 2000
        animacionLogo.interpolator = AccelerateDecelerateInterpolator()

        val aparecerNombre = ObjectAnimator.ofFloat(
            txtNombre, "alpha", 0f, 1f
        )

        val subirNombre = ObjectAnimator.ofFloat(
            txtNombre, "translationY", 50f, 0f
        )

        val animacionNombre = AnimatorSet()
        animacionNombre.playTogether(aparecerNombre, subirNombre)
        animacionNombre.duration = 700

        val animacionEslogan = ObjectAnimator.ofFloat(
            txtEslogan, "alpha", 0f, 1f
        )

        animacionEslogan.duration = 800

        val animacionProgreso = ObjectAnimator.ofInt(
            progressBar, "progress", 0, 100
        )

        animacionProgreso.duration = 5000
        animacionProgreso.interpolator = LinearInterpolator()
        val animacionTextos = AnimatorSet()

        animacionTextos.playSequentially(
            animacionLogo,
            animacionNombre,
            animacionEslogan
        )

        val animacionCompleta = AnimatorSet()

        animacionCompleta.playTogether(
            animacionTextos,
            animacionProgreso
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