package cl.corpaliv.app.viewmodel

object CuentaValidator {
    fun nombre(valor: String) = valor.trim().let { it.isNotEmpty() && it.length <= 100 }
    fun correo(valor: String) = valor.trim().let {
        it.length <= 160 && Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""").matches(it)
    }
    fun usuario(valor: String) = valor.trim().length in 3..60
    fun clave(valor: String) = valor.length >= 8
}
