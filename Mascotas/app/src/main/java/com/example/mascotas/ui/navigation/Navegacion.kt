package com.example.mascotas.ui.navigation

import android.R.attr.type
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mascotas.ui.autenticacion.PantallaLogin
import com.example.mascotas.ui.autenticacion.PantallaRegistroDuenio
import com.example.mascotas.ui.autenticacion.PantallaRegistroPaseador
import com.example.mascotas.ui.autenticacion.ViewModelAutenticacion
import com.example.mascotas.ui.duenio.PantallaInicioDuenio
import com.example.mascotas.ui.duenio.mascotas.PantallaAgregarMascota
import com.example.mascotas.ui.duenio.mascotas.PantallaEditarMascota
import com.example.mascotas.ui.duenio.mascotas.PantallaMisMascotas
import com.example.mascotas.ui.duenio.paseadores.PantallaDetallePaseador
import com.example.mascotas.ui.duenio.paseadores.PantallaListaPaseadores
import com.example.mascotas.ui.duenio.paseadores.PantallaSolicitarPaseo
import com.example.mascotas.ui.duenio.paseos.PantallaDejarReview
import com.example.mascotas.ui.duenio.paseos.PantallaDetallePaseoDuenio
import com.example.mascotas.ui.duenio.paseos.PantallaMonitoreoPaseo
import com.example.mascotas.ui.duenio.paseos.PantallaPaseosDuenio
import com.example.mascotas.ui.paseador.PantallaInicioPaseador
import com.example.mascotas.ui.paseador.paseos.PantallaDetallePaseoPaseador
import com.example.mascotas.ui.paseador.paseos.PantallaPaseosPaseador
import com.example.mascotas.ui.paseador.reviews.PantallaMisReviews

@Composable
fun Navegacion(
    navController: NavHostController,
    sesionIniciada: Boolean,
    tipoUsuario: String?
) {
    val rutaInicio = when {
        !sesionIniciada -> Rutas.Login.ruta
        tipoUsuario == "dueno" -> Rutas.InicioDueno.ruta
        tipoUsuario == "paseador" -> Rutas.InicioPaseador.ruta
        else -> Rutas.Login.ruta
    }

    NavHost(
        navController = navController,
        startDestination = rutaInicio
    ) {

        composable(Rutas.Login.ruta) {
            val viewModel: ViewModelAutenticacion = hiltViewModel()
            PantallaLogin(
                viewModel = viewModel,
                alLoginExitoso = { tipo ->
                    if (tipo == "dueno") {
                        navController.navigate(Rutas.InicioDueno.ruta) {
                            popUpTo(Rutas.Login.ruta) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Rutas.InicioPaseador.ruta) {
                            popUpTo(Rutas.Login.ruta) { inclusive = true }
                        }
                    }
                },
                alRegistroDueno = {
                    navController.navigate(Rutas.RegistroDueno.ruta)
                },
                alRegistroPaseador = {
                    navController.navigate(Rutas.RegistroPaseador.ruta)
                }
            )
        }

        composable(Rutas.RegistroDueno.ruta) {
            val viewModel: ViewModelAutenticacion = hiltViewModel()
            PantallaRegistroDuenio(
                viewModel = viewModel,
                alRegistroExitoso = {
                    navController.popBackStack()
                },
                alVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Rutas.RegistroPaseador.ruta) {
            val viewModel: ViewModelAutenticacion = hiltViewModel()
            PantallaRegistroPaseador(
                viewModel = viewModel,
                alRegistroExitoso = {
                    navController.popBackStack()
                },
                alVolver = {
                    navController.popBackStack()
                }
            )
        }


        composable(Rutas.InicioDueno.ruta) {
            PantallaInicioDuenio(navController)
        }

        composable(Rutas.MisMascotas.ruta) {
            PantallaMisMascotas(navController)
        }

        composable(Rutas.AgregarMascota.ruta) {
            PantallaAgregarMascota(navController)
        }

        composable(
            route = Rutas.EditarMascota.ruta,
            arguments = listOf(navArgument("mascotaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val mascotaId = backStackEntry.arguments?.getInt("mascotaId") ?: 0
            PantallaEditarMascota(navController, mascotaId)
        }

        composable(Rutas.PaseosDueno.ruta) {
            PantallaPaseosDuenio(navController)
        }

        composable(
            route = Rutas.DetallePaseoDueno.ruta,
            arguments = listOf(navArgument("paseoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val paseoId = backStackEntry.arguments?.getInt("paseoId") ?: 0
            PantallaDetallePaseoDuenio(navController, paseoId)
        }

        composable(Rutas.ListaPaseadores.ruta) {
            PantallaListaPaseadores(navController)
        }

        composable(
            route = Rutas.DetallePaseador.ruta,
            arguments = listOf(navArgument("paseadorId") { type = NavType.IntType })
        ) { backStackEntry ->
            val paseadorId = backStackEntry.arguments?.getInt("paseadorId") ?: 0
            PantallaDetallePaseador(navController, paseadorId)
        }

        composable(
            route = Rutas.SolicitarPaseo.ruta,
            arguments = listOf(navArgument("paseadorId") { type = NavType.IntType })
        ) { backStackEntry ->
            val paseadorId = backStackEntry.arguments?.getInt("paseadorId") ?: 0
            PantallaSolicitarPaseo(navController, paseadorId)
        }

        composable(
            route = Rutas.DejarReview.ruta,
            arguments = listOf(navArgument("paseoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val paseoId = backStackEntry.arguments?.getInt("paseoId") ?: 0
            PantallaDejarReview(navController, paseoId)
        }

        composable(
            route = Rutas.MonitoreoPaseo.ruta,
            arguments = listOf(navArgument("paseoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val paseoId = backStackEntry.arguments?.getInt("paseoId") ?: 0
            PantallaMonitoreoPaseo(navController, paseoId)
        }


        composable(Rutas.InicioPaseador.ruta) {
            PantallaInicioPaseador(navController)
        }

        composable(Rutas.PaseosPaseador.ruta) {
            PantallaPaseosPaseador(navController)
        }

        composable(
            route = Rutas.DetallePaseoPaseador.ruta,
            arguments = listOf(navArgument("paseoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val paseoId = backStackEntry.arguments?.getInt("paseoId") ?: 0
            PantallaDetallePaseoPaseador(navController, paseoId)
        }

        composable(Rutas.MisReviews.ruta) {
            PantallaMisReviews(navController)
        }
    }
}