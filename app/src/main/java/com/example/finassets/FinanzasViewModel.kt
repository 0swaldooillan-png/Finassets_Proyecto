package com.example.finassets

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class FinanzasViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtener(application).dao()
    private val prefs = application.getSharedPreferences("finassets_prefs", Context.MODE_PRIVATE)


    val tarjetas: StateFlow<List<Tarjeta>> = dao.observarTarjetas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val movimientos: StateFlow<List<Movimiento>> = dao.observarMovimientos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val metas: StateFlow<List<MetaAhorro>> = dao.observarMetas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val balanceTotal: StateFlow<Double> = tarjetas
        .map { lista -> lista.sumOf { it.saldo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {

        viewModelScope.launch {
            if (!prefs.getBoolean("datos_ejemplo_cargados", false)) {
                if (dao.contarTarjetas() == 0) sembrarDatosDeEjemplo()
                prefs.edit().putBoolean("datos_ejemplo_cargados", true).apply()
            }
        }
    }

    private suspend fun sembrarDatosDeEjemplo() {
        val debito = dao.insertarTarjeta(Tarjeta(nombre = "Débito principal", ultimos4 = "4821", saldo = 12450.75, banco = Banco.BBVA.name)).toInt()
        val credito = dao.insertarTarjeta(Tarjeta(nombre = "Crédito", ultimos4 = "9034", saldo = -3200.00, banco = Banco.BANORTE.name)).toInt()
        val ahorro = dao.insertarTarjeta(Tarjeta(nombre = "Tarjeta de ahorro", ultimos4 = "1177", saldo = 8000.00, banco = Banco.NU.name)).toInt()


        dao.insertarMovimiento(Movimiento(descripcion = "Transferencia a ahorro", monto = 1000.00, fecha = "20 nov", tarjetaId = ahorro))
        dao.insertarMovimiento(Movimiento(descripcion = "Streaming", monto = -199.00, fecha = "22 nov", tarjetaId = credito))
        dao.insertarMovimiento(Movimiento(descripcion = "Supermercado", monto = -850.40, fecha = "23 nov", tarjetaId = debito))
        dao.insertarMovimiento(Movimiento(descripcion = "Depósito de nómina", monto = 6500.00, fecha = "24 nov", tarjetaId = debito))

        dao.insertarMeta(MetaAhorro(nombre = "Viaje", objetivo = 15000.0, ahorrado = 4500.0))
        dao.insertarMeta(MetaAhorro(nombre = "Laptop nueva", objetivo = 25000.0, ahorrado = 12000.0))
    }


    fun agregarMovimiento(descripcion: String, monto: Double, tarjetaId: Int, categoria: String) {
        viewModelScope.launch {
            val fecha = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("d MMM", Locale("es", "MX")))
            dao.registrarMovimiento(
                Movimiento(
                    descripcion = descripcion,
                    monto = monto,
                    fecha = fecha,
                    tarjetaId = tarjetaId,
                    categoria = categoria
                )
            )
        }
    }

    fun agregarMeta(nombre: String, objetivo: Double) {
        viewModelScope.launch {
            dao.insertarMeta(MetaAhorro(nombre = nombre, objetivo = objetivo, ahorrado = 0.0))
        }
    }


    fun abonarAMeta(meta: MetaAhorro, monto: Double, tarjetaId: Int?) {
        viewModelScope.launch {
            if (tarjetaId == null) {
                dao.sumarAhorro(meta.id, monto)
            } else {
                dao.abonarAMetaDesdeTarjeta(
                    metaId = meta.id,
                    tarjetaId = tarjetaId,
                    monto = monto,
                    descripcion = "Ahorro: ${meta.nombre}",
                    fecha = fechaHoy()
                )
            }
        }
    }

    private fun fechaHoy(): String =
        LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM", Locale("es", "MX")))

    fun agregarTarjeta(nombre: String, ultimos4: String, saldo: Double, banco: String) {
        viewModelScope.launch {
            dao.insertarTarjeta(
                Tarjeta(nombre = nombre, ultimos4 = ultimos4, saldo = saldo, banco = banco)
            )
        }
    }

    fun editarTarjeta(tarjeta: Tarjeta) {
        viewModelScope.launch { dao.actualizarTarjeta(tarjeta) }
    }

    fun eliminarTarjeta(tarjetaId: Int) {
        viewModelScope.launch { dao.eliminarTarjetaConMovimientos(tarjetaId) }
    }

    fun editarMovimiento(
        anterior: Movimiento,
        descripcion: String,
        monto: Double,
        tarjetaId: Int,
        categoria: String
    ) {
        viewModelScope.launch {

            val nuevo = anterior.copy(
                descripcion = descripcion,
                monto = monto,
                tarjetaId = tarjetaId,
                categoria = categoria
            )
            dao.editarMovimiento(anterior, nuevo)
        }
    }

    fun eliminarMovimiento(movimiento: Movimiento) {
        viewModelScope.launch { dao.eliminarMovimiento(movimiento) }
    }

    fun editarMeta(meta: MetaAhorro) {
        viewModelScope.launch { dao.actualizarMeta(meta) }
    }

    fun eliminarMeta(metaId: Int) {
        viewModelScope.launch { dao.borrarMetaPorId(metaId) }
    }
}