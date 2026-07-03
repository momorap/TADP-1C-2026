import scala.util.{Try, Success, Failure}

class Jugador(_dinero: Double) {
  var dinero: Double = _dinero

  def alcanzaElDinero(monto: Double): Boolean = {
    this.dinero >= monto
  }

  def verificarMontoApostado(apuesta: Apuesta[_]): Try[Unit] = {
    if (this.alcanzaElDinero(apuesta.monto)) {
      Success(())
    } else {
      Failure(new Exception("No tienes dinero suficiente para esta apuesta."))
    }
  }

  def apostarPorJuego[A](juego: Juego[A], apuesta: Apuesta[A]): Try[Double] = {
    verificarMontoApostado(apuesta).map { _ => //se usa el map de la clase try, no el de listas
      this.dinero -= apuesta.monto
      this.dinero += juego.jugar(apuesta)
      this.dinero
    }

  }
  //jugador inmutable => algo que envuelba al jugador y algo mas o algo que abstraiga
  // hay que hacer el arbol para tomar decisiones
  // ver poquemon con actividades => arbol de lista de decisiones

  def apostar(juegosApuestas: ApuestaJuego[_]): Try[Double] = {
    juegosApuestas match {
      case compuesta: ApuestaJuegoCompuesta =>
        compuesta.juegoApuesta.foldLeft[Try[Double]](Success(this.dinero)) {
          (acumulado, apuestaSimple) =>
            acumulado.flatMap { _ =>
              apostarPorJuego(apuestaSimple.juego, apuestaSimple.apuesta)
                .orElse { // Si falla, continúa sin jugar esta apuesta
                  Success(this.dinero)
                }
            }
        }

      case simple: ApuestaJuegoSimple[_] =>
        apostarPorJuego(simple.juego, simple.apuesta)
    }
  }
  def verificarSuficiente(dinero: Double, monto: Double): Boolean = {
    dinero >= monto
  }

  def distribucionApuesta(juegosApuestas: ApuestaJuego[_]): List[List[(Double, Double)]] = {
    val dineroInicial = this.dinero

    juegosApuestas match {
      case simple: ApuestaJuegoSimple[_] =>
        if (this.dinero >= simple.apuesta.monto) {
          // Obtener ganancias brutas y restar apuesta para obtener neta
          val distribucionBruta = simple.juego.distribucionDeGanancias(simple.apuesta)
          List(distribucionBruta.map { case (ganancia, prob) =>
            val gananciaNeta = ganancia - simple.apuesta.monto
            (gananciaNeta, prob)
          })
        } else {
          // No apostó, ganancia neta = 0
          List(List((0.0, 1.0)))
        }

      case compuesta: ApuestaJuegoCompuesta =>
        val ordenes = compuesta.juegoApuesta.permutations.toList
        ordenes.map { apuestaJuegoCompuesta =>
          apuestaJuegoCompuesta.foldLeft(List((0.0, 1.0))) {
            (lista, apuestaJuegoSimple) =>
              lista.flatMap { case (gananciaAcumulada, probActual) =>
                val dineroActual = dineroInicial + gananciaAcumulada

                if (dineroActual >= apuestaJuegoSimple.apuesta.monto) {
                  // Obtiene la distribución de esta apuesta
                  val distribucion = apuestaJuegoSimple.juego.distribucionDeGanancias(apuestaJuegoSimple.apuesta)

                  // Para cada resultado posible
                  distribucion.map { case (ganancia, probGanancia) =>
                    val gananciaNeta = ganancia - apuestaJuegoSimple.apuesta.monto
                    val gananciaTotalAcumulada = gananciaAcumulada + gananciaNeta
                    val nuevaProb = probActual * (probGanancia / 100.0)
                    (gananciaTotalAcumulada, nuevaProb)
                  }
                } else {
                  // No tiene dinero, se queda con lo que ganó hasta ahora
                  List((gananciaAcumulada, probActual))
                }
              }
          }
        }
    }
  }
  def elegirCombinacionJuego(juegosApuestas: ApuestaJuego[_]) : List[(Double,Double)] ={
    this.distribucionApuesta(juegosApuestas).head // elige la primer opcion
  }
  def montoApostado(juegosApuestas: ApuestaJuego[_]) : Double = {
    juegosApuestas match {
      case simple: ApuestaJuegoSimple[_] => simple.apuesta.monto
      case compuesta: ApuestaJuegoCompuesta =>
        compuesta.juegoApuesta.foldLeft(0.0){case (acumulado, simple) =>
            simple.apuesta.monto + acumulado
        }
    }
  }
}

class JugadorRacional(_dinero: Double)  extends Jugador(_dinero) {

  override def elegirCombinacionJuego(juegosApuestas: ApuestaJuego[_]): List[(Double, Double)] = {
    val listaFinales = this.distribucionApuesta(juegosApuestas)
    val listaPuntajes = listaFinales.map{camino =>
      camino.foldLeft(0.0){ case (acumulado,(ganancia, probabilidad)) =>
        acumulado + (ganancia * probabilidad)
      }
    }

    // Obtener índice del máximo puntaje
    val indiceMaximo = listaPuntajes.zipWithIndex.maxBy(_._1)._2

    // Retornar el camino con el mejor puntaje
    listaFinales(indiceMaximo)

  }
}

//
class JugadorArriesgado(_dinero: Double)  extends Jugador(_dinero) {
  override def elegirCombinacionJuego(juegosApuestas: ApuestaJuego[_]): List[(Double,Double)] = {
    val listaFinales = this.distribucionApuesta(juegosApuestas)
    val mayorganancia = listaFinales.map{ camino =>
      camino.foldLeft(0.0){case (acum,(ganancia,_)) => acum + ganancia}
    }
    val indiceMaximo = mayorganancia.zipWithIndex.maxBy(_._1)._2

    listaFinales(indiceMaximo)
  }
}


class JugadorCauto(_dinero: Double) extends Jugador(_dinero) {
  override def elegirCombinacionJuego(juegosApuestas: ApuestaJuego[_]): List[(Double,Double)] = {
    val montoApostado = this.montoApostado(juegosApuestas)
    val listaFinales = this.distribucionApuesta(juegosApuestas)
    val mayorProb = listaFinales.map{camino =>
      camino.foldLeft(0.0){ case(acum,(ganancia,probabilidad)) =>
      if (ganancia  >= 0 )
          acum + probabilidad
      else
          acum
      }
    }

    val indiceMaximo = mayorProb.zipWithIndex.maxBy(_._1)._2
    listaFinales(indiceMaximo)
  }
}
//(List[(Double, Double)], List[(Double, Double)]) => Boolean
class JugadorOriginal(_dinero: Double ,_condicion: (List[(Double, Double)], List[(Double, Double)]) => Boolean) extends Jugador(_dinero) {
  override def elegirCombinacionJuego(juegosApuestas: ApuestaJuego[_]): List[(Double,Double)] = {
    val listaFinales = this.distribucionApuesta(juegosApuestas)
    listaFinales.reduce { (d1, d2) =>
      if (_condicion(d1, d2)) d1 else d2
    }
  }
}


