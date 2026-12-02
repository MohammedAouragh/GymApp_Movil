package es.elorrieta.gymapp.utils

import android.content.Context
import es.elorrieta.gymapp.R

object TraductorEjercicios {

    fun traducirNombre(context: Context, nombre: String): String {
        return when (nombre) {
            "Sentadillas" -> context.getString(R.string.ej_sentadillas)
            "Flexiones en rodillas" -> context.getString(R.string.ej_flexiones_rodillas)
            "Plancha" -> context.getString(R.string.ej_plancha)
            "Marcha en el sitio" -> context.getString(R.string.ej_marcha)
            "Jumping jacks" -> context.getString(R.string.ej_jumping_jacks)
            "Estiramientos" -> context.getString(R.string.ej_estiramientos)
            "Rotación de hombros" -> context.getString(R.string.ej_rotacion_hombros)
            "Gato-camello" -> context.getString(R.string.ej_gato_camello)
            "Estiramiento de isquiotibiales" -> context.getString(R.string.ej_isquiotibiales)
            "Estiramiento de cuádriceps" -> context.getString(R.string.ej_cuadriceps)
            "Flexiones" -> context.getString(R.string.ej_flexiones)
            "Remo con mancuerna" -> context.getString(R.string.ej_remo)
            "Press de hombros" -> context.getString(R.string.ej_press_hombros)
            "Fondos en banco" -> context.getString(R.string.ej_fondos)
            "Crunch" -> context.getString(R.string.ej_crunch)
            "Plancha lateral" -> context.getString(R.string.ej_plancha_lateral)
            "Elevación de piernas" -> context.getString(R.string.ej_elevacion_piernas)
            "Bicicleta abdominal" -> context.getString(R.string.ej_bicicleta)
            "Burpees" -> context.getString(R.string.ej_burpees)
            "Mountain climbers" -> context.getString(R.string.ej_mountain_climbers)
            "Sentadilla con salto" -> context.getString(R.string.ej_sentadilla_salto)
            "Skipping" -> context.getString(R.string.ej_skipping)
            "Plancha con toque de hombro" -> context.getString(R.string.ej_plancha_toque)
            "Zancadas" -> context.getString(R.string.ej_zancadas)
            "Sentadilla búlgara" -> context.getString(R.string.ej_sentadilla_bulgara)
            "Puente de glúteos" -> context.getString(R.string.ej_puente_gluteos)
            "Saltos al cajón" -> context.getString(R.string.ej_saltos_cajon)
            "Peso muerto con mancuernas" -> context.getString(R.string.ej_peso_muerto)
            "Press de banca con mancuernas" -> context.getString(R.string.ej_press_banca)
            "Dominadas" -> context.getString(R.string.ej_dominadas)
            "Sentadilla goblet" -> context.getString(R.string.ej_sentadilla_goblet)
            "Plancha con peso" -> context.getString(R.string.ej_plancha_peso)
            "Comba" -> context.getString(R.string.ej_comba)
            "Sprints en el sitio" -> context.getString(R.string.ej_sprints)
            "Burpees con flexión" -> context.getString(R.string.ej_burpees_flexion)
            "Escaladores rápidos" -> context.getString(R.string.ej_escaladores)

            else -> nombre
        }
    }


    fun traducirTipo(context: Context, tipo: String): String {
        return when (tipo) {
            "Piernas" -> context.getString(R.string.tipo_piernas)
            "Pecho" -> context.getString(R.string.tipo_pecho)
            "Core" -> context.getString(R.string.tipo_core)
            "Cardio" -> context.getString(R.string.tipo_cardio)
            "Movilidad" -> context.getString(R.string.tipo_movilidad)
            "Espalda" -> context.getString(R.string.tipo_espalda)
            "Hombro" -> context.getString(R.string.tipo_hombro)
            "Tríceps" -> context.getString(R.string.tipo_triceps)
            "Abdomen" -> context.getString(R.string.tipo_abdomen)
            "Glúteos" -> context.getString(R.string.tipo_gluteos)
            "Pliometría" -> context.getString(R.string.tipo_pliometria)

            else -> tipo
        }
    }


    fun traducirDescripcion(
        context: Context,
        descripcion: String?
    ): String {

        return when (descripcion) {

            "Baja la cadera como si te sentaras y sube despacio." ->
                context.getString(R.string.desc_sentadillas)

            "Apoya las rodillas y baja el pecho hasta casi tocar el suelo." ->
                context.getString(R.string.desc_flexiones_rodillas)

            "Mantén el cuerpo recto sobre antebrazos y puntas de los pies." ->
                context.getString(R.string.desc_plancha)

            "Camina sin moverte levantando las rodillas." ->
                context.getString(R.string.desc_marcha)

            "Salta abriendo piernas y brazos a la vez." ->
                context.getString(R.string.desc_jumping_jacks)

            "Estira piernas, espalda y brazos sin rebotes." ->
                context.getString(R.string.desc_estiramientos)

            "Haz círculos amplios con los hombros hacia delante y hacia atrás." ->
                context.getString(R.string.desc_rotacion_hombros)

            "A cuatro patas, arquea y redondea la espalda despacio." ->
                context.getString(R.string.desc_gato_camello)

            "Sentado con las piernas estiradas, lleva las manos hacia los pies." ->
                context.getString(R.string.desc_isquiotibiales)

            "De pie, sujeta el empeine y lleva el talón hacia el glúteo." ->
                context.getString(R.string.desc_cuadriceps)

            "Cuerpo recto, baja el pecho y empuja hacia arriba." ->
                context.getString(R.string.desc_flexiones)

            "Apoyado en un banco, sube la mancuerna hacia la cadera." ->
                context.getString(R.string.desc_remo)

            "Sentado, sube las mancuernas hasta estirar los brazos." ->
                context.getString(R.string.desc_press_hombros)

            "Con las manos en un banco, baja y sube doblando los codos." ->
                context.getString(R.string.desc_fondos)

            "Tumbado, eleva los hombros sin tirar del cuello." ->
                context.getString(R.string.desc_crunch)

            "De lado, sobre un antebrazo, con la cadera alta." ->
                context.getString(R.string.desc_plancha_lateral)

            "Tumbado, sube las piernas rectas y bájalas despacio." ->
                context.getString(R.string.desc_elevacion_piernas)

            "Tumbado, lleva el codo hacia la rodilla contraria alternando." ->
                context.getString(R.string.desc_bicicleta)

            "Agáchate, lleva los pies atrás, vuelve y salta con los brazos arriba." ->
                context.getString(R.string.desc_burpees)

            "En posición de plancha, lleva las rodillas al pecho alternando rápido." ->
                context.getString(R.string.desc_mountain_climbers)

            "Haz una sentadilla y salta hacia arriba al subir." ->
                context.getString(R.string.desc_sentadilla_salto)

            "Corre en el sitio subiendo las rodillas a la altura de la cadera." ->
                context.getString(R.string.desc_skipping)

            "En plancha alta, toca el hombro contrario con cada mano sin mover la cadera." ->
                context.getString(R.string.desc_plancha_toque)

            "Da un paso largo y baja hasta que la rodilla casi toque el suelo." ->
                context.getString(R.string.desc_zancadas)

            "Con un pie apoyado detrás en un banco, baja y sube." ->
                context.getString(R.string.desc_sentadilla_bulgara)

            "Tumbado boca arriba, eleva la cadera apretando los glúteos." ->
                context.getString(R.string.desc_puente_gluteos)

            "Salta encima de un cajón estable y baja con cuidado." ->
                context.getString(R.string.desc_saltos_cajon)

            "Con la espalda recta, baja las mancuernas pegadas a las piernas y sube." ->
                context.getString(R.string.desc_peso_muerto)

            "Tumbado en un banco, empuja las mancuernas hacia arriba." ->
                context.getString(R.string.desc_press_banca)

            "Colgado de una barra, sube hasta que la barbilla pase la barra." ->
                context.getString(R.string.desc_dominadas)

            "Sujeta una mancuerna delante del pecho y haz la sentadilla." ->
                context.getString(R.string.desc_sentadilla_goblet)

            "Plancha sobre antebrazos con un disco sobre la espalda." ->
                context.getString(R.string.desc_plancha_peso)

            "Salta a la comba a ritmo constante." ->
                context.getString(R.string.desc_comba)

            "Corre en el sitio a máxima velocidad durante 20 segundos y descansa 10." ->
                context.getString(R.string.desc_sprints)

            "Burpee completo añadiendo una flexión en el suelo." ->
                context.getString(R.string.desc_burpees_flexion)

            "Mountain climbers al máximo ritmo manteniendo la plancha." ->
                context.getString(R.string.desc_escaladores)

            else -> descripcion ?: ""
        }
    }


    fun traducirWorkout(context: Context, nombre: String): String {
        return when (nombre) {

            "Iniciación cuerpo completo" ->
                context.getString(R.string.workout_1)

            "Cardio suave" ->
                context.getString(R.string.workout_2)

            "Movilidad y estiramientos" ->
                context.getString(R.string.workout_3)

            "Fuerza tren superior" ->
                context.getString(R.string.workout_4)

            "Core y abdominales" ->
                context.getString(R.string.workout_5)

            "HIIT quemagrasa" ->
                context.getString(R.string.workout_6)

            "Piernas y glúteos" ->
                context.getString(R.string.workout_7)

            "Fuerza total avanzada" ->
                context.getString(R.string.workout_8)

            "Resistencia y cardio intenso" ->
                context.getString(R.string.workout_9)

            else -> nombre
        }
    }
}