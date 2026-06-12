import scala.util.{Try, Success, Failure}

trait Juego[T] {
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
}

// Tu abstracción genérica que ahorra código repetido
sealed trait ResultadoMoneda
case object ResultadoCara extends ResultadoMoneda
case object ResultadoCruz extends ResultadoMoneda

object caraCruz extends Juego[ResultadoMoneda] {
  override val _jugadas: List[Jugada[ResultadoMoneda]] = List(cara, cruz)

  override def ejecutar: ResultadoMoneda = {
    scala.util.Random.shuffle(this.jugadas).head match {
      case `cara` => ResultadoCara
      case `cruz` => ResultadoCruz
    }
  }
}

object ruleta extends Juego[Int] {
  override val _jugadas: List[Jugada[Int]] = List(par, impar, rojo, negro, primerDocena, segundaDocena, tercerDocena)

  override def ejecutar: Int = {
    scala.util.Random.shuffle(0 to 36).head
  }
}


