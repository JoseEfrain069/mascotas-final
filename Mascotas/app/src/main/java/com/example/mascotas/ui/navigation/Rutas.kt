package com.example.mascotas.ui.navigation

sealed class Rutas(val ruta: String) {
    object Login : Rutas("login")
    object RegistroDueno : Rutas("registro_duenio")
    object RegistroPaseador : Rutas("registro_paseador")

    object InicioDueno : Rutas("inicio_duenio")
    object MisMascotas : Rutas("mis_mascotas")
    object AgregarMascota : Rutas("agregar_mascota")
    object EditarMascota : Rutas("editar_mascota/{mascotaId}") {
        fun crearRuta(mascotaId: Int) = "editar_mascota/$mascotaId"
    }
    object PaseosDueno : Rutas("paseos_duenio")
    object DetallePaseoDueno : Rutas("detalle_paseo_duenio/{paseoId}") {
        fun crearRuta(paseoId: Int) = "detalle_paseo_duenio/$paseoId"
    }
    object ListaPaseadores : Rutas("lista_paseadores")
    object DetallePaseador : Rutas("detalle_paseador/{paseadorId}") {
        fun crearRuta(paseadorId: Int) = "detalle_paseador/$paseadorId"
    }
    object SolicitarPaseo : Rutas("solicitar_paseo/{paseadorId}") {
        fun crearRuta(paseadorId: Int) = "solicitar_paseo/$paseadorId"
    }
    object MonitoreoPaseo : Rutas("monitoreo_paseo/{paseoId}") {
        fun crearRuta(paseoId: Int) = "monitoreo_paseo/$paseoId"
    }
    object DejarReview : Rutas("dejar_review/{paseoId}") {
        fun crearRuta(paseoId: Int) = "dejar_review/$paseoId"
    }

    object InicioPaseador : Rutas("inicio_paseador")
    object PaseosPaseador : Rutas("paseos_paseador")
    object DetallePaseoPaseador : Rutas("detalle_paseo_paseador/{paseoId}") {
        fun crearRuta(paseoId: Int) = "detalle_paseo_paseador/$paseoId"
    }
    object MisReviews : Rutas("mis_reviews")
}