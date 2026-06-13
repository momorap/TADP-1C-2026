import scala.util.{Try, Success, Failure}



trait Juego[T]  {
  val _sucesos : Sucesos[T]
  def sucesos: Sucesos[T] = _sucesos
  def _jugadas: List[Jugada[T]]
  def jugadas: List[Jugada[T]] = _jugadas

  def ejecutar: T

  def jugadaValida(jugada: Jugada[T]): Boolean = {
    if (jugadas.contains(jugada)) {
      true
    } else {
      throw new IllegalArgumentException("apuesta invalida")
    }
  }

  def jugar(apuesta: Apuesta[T]): Double = {
    apuesta match {
      // Agregamos [T] aquí para evitar el error de inferencia T$1
      case ApuestaSimple[T](jugada, monto) =>
      this.jugadaValida(jugada)
      val resultado = this.ejecutar
      jugada.dineroADevolver(resultado, monto)

      // Agregamos [T] aquí también para la lista compuesta
      case ApuestaCompuesta[T](listaApuestas) =>
      val resultado = this.ejecutar
      listaApuestas.foldLeft(0.0) { (plataAcumulada, apuestaIndividual) =>
      this.jugadaValida(apuestaIndividual.jugada)
      val plataGanada = apuestaIndividual.jugada.dineroADevolver(resultado, apuestaIndividual.monto)
      plataAcumulada + plataGanada
    }
    }
  }
  def distribucionDeResultados() : List[(T, Double)] = {
    distribucion.asignarProbabilidades[T](this.sucesos)
  }

  def distribucionDeGanancias(apuesta: Apuesta[T]): List[(Double, Double)] = {
    val listaConProbabilidadesSucesos = distribucion.asignarProbabilidades[T](this.sucesos)
    apuesta match {
      case ApuestaSimple[T] (jugada, monto) => // TODO PASAR LOGICA A METODO
        val probabilidadDeGanar = listaConProbabilidadesSucesos.foldLeft (0.0) {
          case (probAcumulada, (suceso, probabilidad) ) =>
            if jugada.ganaste (suceso) then probAcumulada + probabilidad else probAcumulada
    }
        val posibleGanancia = jugada.multiplicador * monto
        List(
          (posibleGanancia, probabilidadDeGanar),
          (0.0, 100.0 - probabilidadDeGanar)
        )
    // TODO CASE APUESTA COMPUESTA
    }
  }
}

trait Ejecucion[T] {
  val _sucesos: Sucesos[T]
  def ejecutar: T = {

    val lista = _sucesos match {
      case sucesosEquiprobables: SucesosEquiprobables[T] => sucesosEquiprobables.lista
      case sucesosAPonderar: SucesosAPonderar[T] => sucesosAPonderar.lista.flatMap { case (suceso, peso) =>
        List.fill(peso)(suceso) // Repite 'suceso' 'peso' veces
      }
    }
    println(lista)
    scala.util.Random.shuffle(lista).head
  }
}


// Tu abstracción genérica que ahorra código repetido
sealed trait ResultadoMoneda
case object ResultadoCara extends ResultadoMoneda
case object ResultadoCruz extends ResultadoMoneda


class caraCruz(val _sucesos: Sucesos[ResultadoMoneda])  extends Juego[ResultadoMoneda] with Ejecucion[ResultadoMoneda] {
  override val _jugadas: List[Jugada[ResultadoMoneda]] = List(cara, cruz)

}

class ruleta(val _sucesos: Sucesos[Int]) extends Juego[Int] with Ejecucion[Int] {
  override val _jugadas: List[Jugada[Int]] = List(par, impar, rojo, negro, primerDocena, segundaDocena, tercerDocena)


}




