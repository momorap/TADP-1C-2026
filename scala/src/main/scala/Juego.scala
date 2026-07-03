import scala.util.{Try, Success, Failure}



trait Juego[T]  {
  val _sucesos : Sucesos[T]
  def sucesos: Sucesos[T] = _sucesos
  def _jugadas: List[Jugada[T]]
  def jugadas: List[Jugada[T]] = _jugadas

  def ejecutar: T

  def jugadaValida(jugada: Jugada[T]): Boolean = { // Meter try si o si
    if (jugadas.contains(jugada)) {
      true
    } else {
      throw new IllegalArgumentException("apuesta invalida")
    }
  }

  def jugar(apuesta: Apuesta[T]): Double = {
    apuesta match {
      case ApuestaSimple[T](jugada, monto) =>
      this.jugadaValida(jugada)
      val resultado = this.ejecutar
      jugada.dineroADevolver(resultado, monto)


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

  def distribucionApuestaSimple(jugada: Jugada[T], monto: Double): List[(Double, Double)] = {
    val listaConProbabilidadesSucesos = this.distribucionDeResultados()
    val probabilidadDeGanar = listaConProbabilidadesSucesos.foldLeft(0.0) {
      case (probAcumulada, (suceso, probabilidad)) =>
        if jugada.ganaste(suceso) then probAcumulada + probabilidad else probAcumulada
    }
    val posibleGanancia = jugada.multiplicador * monto
    List(
      (posibleGanancia, probabilidadDeGanar),
      (0.0, 100.0 - probabilidadDeGanar)
    )
  }
 // orden lista (GANANCIA , PROBABILIDAD)
  def distribucionApuestaCompuesta(distribuciones: List[List[(Double, Double)]]) :  List[(Double, Double)] = {
    distribuciones.foldLeft(List((0.0, 1.0))) { (acumulado, distribucion) =>
      acumulado.flatMap { case (gananciasActuales, probActual) =>
        distribucion.map { case (gananciaNueva, probNueva) =>
          (gananciasActuales + gananciaNueva, probActual * (probNueva / 100.0))
        }
      }
    }
  }

  def distribucionDeGanancias(apuesta: Apuesta[T]): List[(Double, Double)] = {
    apuesta match {
      case ApuestaSimple[T] (jugada, monto) => this.distribucionApuestaSimple(jugada,monto)// TODO PASAR LOGICA A METODO

      case ApuestaCompuesta[T](listaApuestas) =>
       val distSimples = listaApuestas.map{ apuesta =>
           this.distribucionApuestaSimple(apuesta._1,apuesta._2)}
           this.distribucionApuestaCompuesta(distSimples)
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

sealed trait ResultadoMoneda
case object ResultadoCara extends ResultadoMoneda
case object ResultadoCruz extends ResultadoMoneda


class caraCruz(val _sucesos: Sucesos[ResultadoMoneda])  extends Juego[ResultadoMoneda] with Ejecucion[ResultadoMoneda] {
  override val _jugadas: List[Jugada[ResultadoMoneda]] = List(cara, cruz)

}

class ruleta(val _sucesos: Sucesos[Int]) extends Juego[Int] with Ejecucion[Int] {
  override val _jugadas: List[Jugada[Int]] = List(par, impar, rojo, negro, primerDocena, segundaDocena, tercerDocena) ++ apuestasAlNumero

}





