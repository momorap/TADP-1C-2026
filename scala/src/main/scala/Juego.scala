
trait Juego[A <: Apuesta] (val jugadas : List[Jugada]) {
  def jugar (apuestas:A): Double =

  def ejecutar : Object
}

trait JuegoApuestaSimple extends Juego[Apuesta] {
  override def jugar(apuestas: Apuesta): Double =
    resultado = this.ejecutar()
    return apuestas.jugada.dineroADevolver(resultado, apuesta.monto)
}

trait JuegoApuestaCompuesta extends Juego[Apuesta] {
  override def jugar(apuestas: List<Apuesta>): Double = {
    resultado = this.ejecutar()
    return // TODO FOLD
  }
}


/*
trait Resultado
case object Cruz extends Resultado
case object Cara extends Resultado
*/

trait Jugada(val _multiplicador: Double) {
  def dineroADevolver(resultado: Object, unMonto: Double): Double = {
    if (this.ganaste(resultado))
      unMonto * this.multiplicador
    else
      0
  }

  def multiplicador: Double = _multiplicador
  def ganaste (resultado: Object): Boolean
}

class CaraCruz extends Juego {

  def tirarMoneda(): String{

  }

  def jugar(apuesta: Apuesta): Double = {
    //ver a qué jugada del juego quiere jugar
    //tirar la moneda
    //llamar a la jugada con el resultado y la plata apostada
  }
}

object cara extends Jugada(_multiplicador = 2) {
  override def ganaste(resultado: Object): Boolean = {
    resultado.equals("Cara")
  }
}

object cruz extends Jugada (_multiplicador = 2){
  override def ganaste(resultado: Object): Boolean = {
    resultado.equals("Cruz")
  }
}

class Apuesta (_unaJugada: Jugada, _unMonto:Double) {
  def jugada : Jugada = _unaJugada
  def monto : Double = _unMonto
}

trait ApuestaCompuesta (val _apuestas : List[Apuesta]) extends Apuesta

