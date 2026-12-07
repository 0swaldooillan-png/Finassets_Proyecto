package com.example.finassets
import androidx.lifecycle.viewmodel.compose.viewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.viewmodel.compose.viewModel


sealed class Pantalla(val ruta: String, val titulo: String, val icono: ImageVector) {
    object Inicio : Pantalla("inicio", "Inicio", Icons.Filled.Home)
    object Tarjetas : Pantalla("tarjetas", "Tarjetas", Icons.Filled.AccountBox)
    object Movimientos : Pantalla("movimientos", "Movimientos", Icons.AutoMirrored.Filled.List)
    object Inversiones : Pantalla("inversiones", "Inverciones", Icons.Filled.Star)
    object Ahorros : Pantalla("ahorros", "Ahorros", Icons.Filled.Favorite)

    object Asesoria : Pantalla("asesoria", "Asesoría", Icons.Filled.Info)
}

val pantallas = listOf(
    Pantalla.Inicio,
    Pantalla.Tarjetas,
    Pantalla.Movimientos,
    Pantalla.Ahorros,
    Pantalla.Inversiones,
    Pantalla.Asesoria
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinassetsTheme {
                AppFinanciera()
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFinanciera() {
    val navController = rememberNavController()
    val vm: FinanzasViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinoActual = backStackEntry?.destination
    val titulo = if (destinoActual?.route == Pantalla.Inicio.ruta) "Finassets"
    else pantallas.firstOrNull { it.ruta == destinoActual?.route }?.titulo ?: "Finassets"

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text(titulo) })
        },
        bottomBar = {
            NavigationBar {
                pantallas.forEach { pantalla ->
                    NavigationBarItem(
                        selected = destinoActual?.hierarchy?.any { it.route == pantalla.ruta } == true,
                        onClick = {
                            navController.navigate(pantalla.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(pantalla.icono, contentDescription = pantalla.titulo) },
                        label = { Text(pantalla.titulo, maxLines = 1) },
                        alwaysShowLabel = false
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Pantalla.Inicio.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Pantalla.Inicio.ruta) { PantallaInicio(vm) }
            composable(Pantalla.Tarjetas.ruta) { PantallaTarjetas(vm) }
            composable(Pantalla.Movimientos.ruta) { PantallaMovimientos(vm) }
            composable(Pantalla.Ahorros.ruta) { PantallaAhorros(vm) }
            composable(Pantalla.Inversiones.ruta) { PantallaInversiones() }
            composable(Pantalla.Asesoria.ruta) { PantallaAsesoria() }
        }
    }
}


@Composable
fun PantallaVacia(titulo: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = titulo, style = MaterialTheme.typography.headlineMedium)
    }
}
