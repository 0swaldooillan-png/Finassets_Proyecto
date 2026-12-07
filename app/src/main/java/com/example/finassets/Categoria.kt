package com.example.finassets


enum class Categoria(val nombre: String, val emoji: String, val esIngreso: Boolean = false) {
    COMIDA("Comida", "🍽️"),
    TRANSPORTE("Transporte", "🚌"),
    SERVICIOS("Servicios", "💡"),
    SALUD("Salud", "🩺"),
    ENTRETENIMIENTO("Entretenimiento", "🎬"),
    COMPRAS("Compras", "🛍️"),
    EDUCACION("Educación", "🎓"),
    AHORRO("Ahorro", "🐷"),
    OTROS("Otros gastos", "🧾"),
    NOMINA("Nómina", "💼", esIngreso = true),
    OTRO_INGRESO("Otro ingreso", "💰", esIngreso = true);

    companion object {
        fun desde(clave: String): Categoria = entries.firstOrNull { it.name == clave } ?: OTROS


        fun deTipo(esGasto: Boolean): List<Categoria> = entries.filter { it.esIngreso == !esGasto }

        fun porDefecto(esGasto: Boolean): Categoria = if (esGasto) OTROS else OTRO_INGRESO
    }
}

