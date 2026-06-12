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

  def apostar[A](juego: Juego[A], apuesta: Apuesta[A]): Try[Double] = {
    verificarMontoApostado(apuesta).map { _ => //se usa el map de la clase try, no el de listas
      this.dinero -= apuesta.monto
      this.dinero += juego.jugar(apuesta)
      this.dinero
    }
  }
}