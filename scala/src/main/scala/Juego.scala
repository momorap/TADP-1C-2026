trait Juego[A <: Apuesta]  {

  def _jugadas: List[Jugada]
  def jugadas: List[Jugada] = _jugadas
  def jugar (apuesta:A): Double
  def ejecutar : Object
}

trait JuegoApuestaSimple extends Juego[Apuesta] {
  override def jugar(apuesta: Apuesta): Double =
   val resultado : Object = this.ejecutar
    return apuesta.jugada.dineroADevolver(resultado, apuesta.monto)
}

trait JuegoApuestaCompuesta extends Juego[apuestaCompuesta] {
  override def jugar(apuesta: apuestaCompuesta): Double = {
     val resultado : Object = this.ejecutar
       apuesta.apuestasSimples.foldLeft(0.0) { (plataAcumulada, apuestaIndividual) =>
       val plataGanada = apuestaIndividual.jugada.dineroADevolver(resultado, apuestaIndividual.monto)
       plataAcumulada + plataGanada
    }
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

object CaraCruz extends JuegoApuestaSimple{

  override val _jugadas: List[Jugada] = List(cara, cruz)

  override def ejecutar: Object = {
    val jugadasMezcladas = scala.util.Random.shuffle(this.jugadas)
    return jugadasMezcladas.head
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

 trait apuestaCompuesta (val _apuestas : List[Apuesta]) extends Apuesta{
   def apuestasSimples : List[Apuesta] = _apuestas
 }

