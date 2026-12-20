package com.latiendita.data

class Cliente(
    var nombre: String,
    var apellido: String,
    var rut: String,
    var correo: String,
    var telefono: String,
    var clave: String
) {
    operator fun component1() = nombre
    operator fun component2() = apellido
    operator fun component3() = rut
    operator fun component4() = correo
    operator fun component5() = telefono
    operator fun component6() = clave

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Cliente) return false
        return rut == other.rut && correo == other.correo
    }

    override fun hashCode(): Int = 31 * rut.hashCode() + correo.hashCode()
}
