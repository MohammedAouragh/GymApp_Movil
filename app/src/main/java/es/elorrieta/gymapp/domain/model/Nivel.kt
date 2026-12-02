package es.elorrieta.gymapp.domain.model

data class Nivel(
    val valor: Int,
    val nombre: String
){
    override fun toString(): String {
        return nombre
    }
}