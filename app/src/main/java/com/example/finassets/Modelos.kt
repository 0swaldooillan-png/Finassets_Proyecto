package com.example.finassets

import androidx.room.Entity
import androidx.room.PrimaryKey




@Entity
data class Tarjeta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val ultimos4: String,
    val saldo: Double,
    val banco: String = "OTRO"
)


@Entity
data class Movimiento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val descripcion: String,
    val monto: Double,
    val fecha: String,
    val tarjetaId: Int,
    val fechaMillis: Long = System.currentTimeMillis(),
    val categoria: String = "OTROS"
)

@Entity
data class MetaAhorro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val objetivo: Double,
    val ahorrado: Double
)