package es.elorrieta.gymapp

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import es.elorrieta.gymapp.databinding.ActivityLogoBinding

class LogoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogoBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.imgLogo.alpha = 0f
        binding.imgLogo.scaleX = 0.5f
        binding.imgLogo.scaleY = 0.5f

        binding.txtNombre.alpha = 0f
        binding.txtNombre.translationY = 50f

        binding.txtEslogan.alpha = 0f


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
        animacionLogo.playTogether(aparecer, crecerX, crecerY)
        animacionLogo.duration = 1000
        animacionLogo.interpolator = AccelerateDecelerateInterpolator()

        val aparecerNombre = ObjectAnimator.ofFloat(
            binding.txtNombre, "alpha", 0f, 1f
        )

        val subirNombre = ObjectAnimator.ofFloat(
            binding.txtNombre, "translationY", 50f, 0f
        )

        val animacionNombre = AnimatorSet()
        animacionNombre.playTogether(aparecerNombre, subirNombre)
        animacionNombre.duration = 600

        val animacionEslogan = ObjectAnimator.ofFloat(
            binding.txtEslogan, "alpha", 0f, 1f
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


            }
        })

        animacionCompleta.start()
    }
}