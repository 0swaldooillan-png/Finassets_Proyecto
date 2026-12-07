package com.example.finassets

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


@Dao
abstract class FinanzasDao {


    @Query("SELECT * FROM Tarjeta ORDER BY id")
    abstract fun observarTarjetas(): Flow<List<Tarjeta>>


    @Query("SELECT * FROM Movimiento ORDER BY id DESC")
    abstract fun observarMovimientos(): Flow<List<Movimiento>>

    @Query("SELECT * FROM MetaAhorro ORDER BY id")
    abstract fun observarMetas(): Flow<List<MetaAhorro>>

    @Query("SELECT COUNT(*) FROM Tarjeta")
    abstract suspend fun contarTarjetas(): Int


    @Insert
    abstract suspend fun insertarTarjeta(tarjeta: Tarjeta): Long

    @Insert
    abstract suspend fun insertarMovimiento(movimiento: Movimiento)

    @Insert
    abstract suspend fun insertarMeta(meta: MetaAhorro)

    @Query("UPDATE Tarjeta SET saldo = saldo + :monto WHERE id = :tarjetaId")
    abstract suspend fun sumarSaldo(tarjetaId: Int, monto: Double)

    @Query("UPDATE MetaAhorro SET ahorrado = ahorrado + :monto WHERE id = :metaId")
    abstract suspend fun sumarAhorro(metaId: Int, monto: Double)


    @Transaction
    open suspend fun registrarMovimiento(movimiento: Movimiento) {
        insertarMovimiento(movimiento)
        sumarSaldo(movimiento.tarjetaId, movimiento.monto)
    }

    @Update
    abstract suspend fun actualizarTarjeta(tarjeta: Tarjeta)

    @Query("DELETE FROM Movimiento WHERE tarjetaId = :tarjetaId")
    abstract suspend fun borrarMovimientosDeTarjeta(tarjetaId: Int)

    @Query("DELETE FROM Tarjeta WHERE id = :tarjetaId")
    abstract suspend fun borrarTarjetaPorId(tarjetaId: Int)


    @Transaction
    open suspend fun eliminarTarjetaConMovimientos(tarjetaId: Int) {
        borrarMovimientosDeTarjeta(tarjetaId)
        borrarTarjetaPorId(tarjetaId)
    }

    @Update
    abstract suspend fun actualizarMovimiento(movimiento: Movimiento)

    @Query("DELETE FROM Movimiento WHERE id = :movimientoId")
    abstract suspend fun borrarMovimientoPorId(movimientoId: Int)


    @Transaction
    open suspend fun editarMovimiento(anterior: Movimiento, nuevo: Movimiento) {
        sumarSaldo(anterior.tarjetaId, -anterior.monto)
        actualizarMovimiento(nuevo)
        sumarSaldo(nuevo.tarjetaId, nuevo.monto)
    }


    @Transaction
    open suspend fun eliminarMovimiento(movimiento: Movimiento) {
        sumarSaldo(movimiento.tarjetaId, -movimiento.monto)
        borrarMovimientoPorId(movimiento.id)
    }

    @Update
    abstract suspend fun actualizarMeta(meta: MetaAhorro)

    @Query("DELETE FROM MetaAhorro WHERE id = :metaId")
    abstract suspend fun borrarMetaPorId(metaId: Int)


    @Transaction
    open suspend fun abonarAMetaDesdeTarjeta(
        metaId: Int,
        tarjetaId: Int,
        monto: Double,
        descripcion: String,
        fecha: String
    ) {
        sumarAhorro(metaId, monto)
        registrarMovimiento(
            Movimiento(
                descripcion = descripcion,
                monto = -monto,
                fecha = fecha,
                tarjetaId = tarjetaId,
                categoria = "AHORRO"
            )
        )
    }
}