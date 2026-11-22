
package es.elorrieta.gymapp.fragments

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.elorrieta.gymapp.databinding.FragmentLogoBinding

class LogoFragment : Fragment() {

    private lateinit var binding: FragmentLogoBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentLogoBinding.inflate(
            inflater, container, false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Estado inicial
        binding.imgLogo.alpha = 0f
        binding.imgLogo.scaleX = 0.5f
        binding.imgLogo.scaleY = 0.5f

        binding.txtNombre.alpha = 0f
        binding.txtNombre.translationY = 50f

        binding.txtEslogan.alpha = 0f

        // Animación del logo
        val aparecer = ObjectAnimator.ofFloat(
            binding.imgLogo, "alpha", 0f, 1f
        )

        val crecerX = ObjectAnimator.ofFloat(
            binding.imgLogo, "scaleX", 0.5f, 1f
        )

        val crecerY = ObjectAnimator.ofFloat(
            binding.imgLogo, "scaleY", 0.5f, 1f
        )

        val animacionLogo = AnimatorSet()
        animacionLogo.playTogether(
            aparecer, crecerX, crecerY
        )
        animacionLogo.duration = 2000

        // Animación del nombre
        val aparecerNombre = ObjectAnimator.ofFloat(
            binding.txtNombre, "alpha", 0f, 1f
        )

        val subirNombre = ObjectAnimator.ofFloat(
            binding.txtNombre, "translationY", 50f, 0f
        )

        val animacionNombre = AnimatorSet()
        animacionNombre.playTogether(
            aparecerNombre, subirNombre
        )
        animacionNombre.duration = 800

        // Animación del eslogan
        val animacionEslogan = ObjectAnimator.ofFloat(
            binding.txtEslogan, "alpha", 0f, 1f
        )
        animacionEslogan.duration = 700

        // Animación completa
        val animacionCompleta = AnimatorSet()

        animacionCompleta.playSequentially(
            animacionLogo,
            animacionNombre,
            animacionEslogan
        )

        // Ir al Login
        animacionCompleta.addListener(
            object : AnimatorListenerAdapter() {

                override fun onAnimationEnd(animation: Animator) {

                    if (isAdded) {
                        findNavController().navigate(
                            LogoFragmentDirections
                                .actionLogoFragmentToLoginFragment()
                        )
                    }
                }
            }
        )

        animacionCompleta.start()
    }
}
