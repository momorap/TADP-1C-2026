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
}

// Tu abstracción genérica que ahorra código repetido
sealed trait ResultadoMoneda
case object ResultadoCara extends ResultadoMoneda
case object ResultadoCruz extends ResultadoMoneda


class caraCruz(val _sucesos: Sucesos[ResultadoMoneda])  extends Juego[ResultadoMoneda] {
  override val _jugadas: List[Jugada[ResultadoMoneda]] = List(cara, cruz)



  override def ejecutar: ResultadoMoneda = {
    val lista = _sucesos match {
      case sucesosEquiprobables: SucesosEquiprobables[ResultadoMoneda] => sucesosEquiprobables.lista
      case sucesosAPonderar: SucesosAPonderar[ResultadoMoneda] =>  sucesosAPonderar.lista.flatMap { case (suceso, peso) =>
        List.fill(peso)(suceso)  // Repite 'suceso' 'peso' veces
      }
    }
    scala.util.Random.shuffle(lista).head
  }
}
/*
object ruleta extends Juego[Int] {
  override val _jugadas: List[Jugada[Int]] = List(par, impar, rojo, negro, primerDocena, segundaDocena, tercerDocena)

  override def ejecutar: Int = {
    scala.util.Random.shuffle(0 to 36).head
  }
}

 */


