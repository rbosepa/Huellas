package com.example.huellas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.huellas.ui.theme.*
import kotlinx.coroutines.launch

sealed class Pantalla(val ruta: String) {
    object Mascotas : Pantalla("mascotas")
    object Agenda : Pantalla("agenda")
    object Parques : Pantalla("parques")
    object Nueva : Pantalla("nueva")
    object Ficha : Pantalla("ficha/{mascotaId}") {
        fun conId(id: Long) = "ficha/$id"
    }
    object NuevoEvento : Pantalla("evento/{mascotaId}") {
        fun conId(id: Long) = "evento/$id"
    }
}

@Composable
fun HuellasNav() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val ocultarBarra = rutaActual == Pantalla.Nueva.ruta ||
            rutaActual == Pantalla.Ficha.ruta ||
            rutaActual == Pantalla.NuevoEvento.ruta

    Scaffold(
        bottomBar = {
            if (!ocultarBarra) {
                BarraInferior(
                    rutaActual = rutaActual,
                    onIr = { ruta ->
                        navController.navigate(ruta) {
                            popUpTo(Pantalla.Mascotas.ruta)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Pantalla.Mascotas.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Pantalla.Mascotas.ruta) {
                PantallaMascotas(
                    onNueva = { navController.navigate(Pantalla.Nueva.ruta) },
                    onAbrir = { id -> navController.navigate(Pantalla.Ficha.conId(id)) }
                )
            }
            composable(Pantalla.Agenda.ruta) {
                PantallaAgenda(
                    onAbrir = { id -> navController.navigate(Pantalla.Ficha.conId(id)) }
                )
            }
            composable(Pantalla.Parques.ruta) {
                PantallaParques()
            }
            composable(Pantalla.Nueva.ruta) {
                PantallaNuevaMascota(
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(
                route = Pantalla.Ficha.ruta,
                arguments = listOf(navArgument("mascotaId") { type = NavType.LongType })
            ) { entrada ->
                val id = entrada.arguments?.getLong("mascotaId") ?: 0L
                PantallaFicha(
                    mascotaId = id,
                    onVolver = { navController.popBackStack() },
                    onNuevoEvento = { navController.navigate(Pantalla.NuevoEvento.conId(id)) }
                )
            }
            composable(
                route = Pantalla.NuevoEvento.ruta,
                arguments = listOf(navArgument("mascotaId") { type = NavType.LongType })
            ) { entrada ->
                val id = entrada.arguments?.getLong("mascotaId") ?: 0L
                PantallaNuevoEvento(
                    mascotaId = id,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun BarraInferior(rutaActual: String?, onIr: (String) -> Unit) {
    val opciones = listOf(
        Triple(Pantalla.Mascotas, R.drawable.ic_pets, "Mascotas"),
        Triple(Pantalla.Agenda, R.drawable.ic_agenda, "Agenda"),
        Triple(Pantalla.Parques, R.drawable.ic_parques, "Parques")
    )

    NavigationBar(containerColor = Color.White) {
        opciones.forEach { (pantalla, icono, texto) ->
            NavigationBarItem(
                selected = rutaActual == pantalla.ruta,
                onClick = { onIr(pantalla.ruta) },
                icon = { Icon(painter = painterResource(id = icono), contentDescription = texto) },
                label = { Text(text = texto) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Verde,
                    selectedTextColor = Verde,
                    indicatorColor = VerdeClaro,
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario
                )
            )
        }
    }
}

@Composable
fun PantallaProvisional(titulo: String) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Text(text = titulo, fontSize = 24.sp)
    }
}

@Composable
fun PantallaNuevaMascota(onVolver: () -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val dao = (contexto.applicationContext as HuellasApp).db.mascotaDao()
    val scope = rememberCoroutineScope()

    FormularioMascota(
        onGuardar = { nombre, especie, nacimiento ->
            scope.launch {
                dao.insertar(Mascota(nombre = nombre, especie = especie, nacimiento = nacimiento))
                onVolver()
            }
        },
        onCancelar = onVolver,
        modifier = modifier
    )
}

@Composable
fun PantallaFicha(
    mascotaId: Long,
    onVolver: () -> Unit,
    onNuevoEvento: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    val db = (contexto.applicationContext as HuellasApp).db
    val mascotaDao = db.mascotaDao()
    val eventoDao = db.eventoDao()
    val flujoMascota = remember(mascotaId) { mascotaDao.observarPorId(mascotaId) }
    val flujoEventos = remember(mascotaId) { eventoDao.observarDeMascota(mascotaId) }
    val mascota by flujoMascota.collectAsState(initial = null)
    val eventos by flujoEventos.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    val actual = mascota
    if (actual != null) {
        FichaMascota(
            mascota = actual,
            eventos = eventos,
            onVolver = onVolver,
            onNuevoEvento = onNuevoEvento,
            onBorrarEvento = { evento ->
                scope.launch { eventoDao.borrar(evento) }
            },
            onEliminar = {
                scope.launch {
                    mascotaDao.borrar(actual)
                    onVolver()
                }
            },
            modifier = modifier
        )
    }
}

@Composable
fun PantallaNuevoEvento(mascotaId: Long, onVolver: () -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val dao = (contexto.applicationContext as HuellasApp).db.eventoDao()
    val scope = rememberCoroutineScope()

    FormularioEvento(
        onGuardar = { tipo, fecha, repeticionDias, notas ->
            scope.launch {
                dao.insertar(
                    Evento(
                        mascotaId = mascotaId,
                        tipo = tipo,
                        fecha = fecha,
                        repeticionDias = repeticionDias,
                        notas = notas
                    )
                )
                onVolver()
            }
        },
        onCancelar = onVolver,
        modifier = modifier
    )
}