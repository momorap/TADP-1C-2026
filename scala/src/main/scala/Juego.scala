import scala.util.Try

trait Juego {

  def _jugadas: List[Jugada]

  def jugadas: List[Jugada] = _jugadas

  //def jugar (apuesta:A): Double
  def ejecutar: Object

  def jugadaValida(jugada: Jugada): Boolean = {
    if (jugadas.contains(jugada)) { // TODO REVISAR SI NO SE PUEDE HACER CON MONADAS
      true
    } else {
      throw IllegalArgumentException("apuesta invalida")
    }

  }

  def jugar(apuesta: Apuesta): Double = {
    apuesta match {
      case  simple: ApuestaSimple =>
        this.jugadaValida(simple.jugada)
        val resultado: Object = this.ejecutar
        return simple.jugada.dineroADevolver(resultado, simple.monto)

      case compuesta:  ApuestaCompuesta =>
        val resultado: Object = this.ejecutar
        compuesta.apuestasSimples.foldLeft(0.0) { (plataAcumulada, apuestaIndividual) =>
          this.jugadaValida(apuestaIndividual.jugada)
          val plataGanada = apuestaIndividual.jugada.dineroADevolver(resultado, apuestaIndividual.monto)
          plataAcumulada + plataGanada
        }
    }
  }
}
/*
trait JuegoApuestaSimple extends Juego[Apuesta] {
  override def jugar(apuesta: Apuesta): Double ={
    this.jugadaValida(apuesta.jugada)
    val resultado : Object = this.ejecutar
    return apuesta.jugada.dineroADevolver(resultado, apuesta.monto)
  }
}

trait JuegoApuestaCompuesta extends Juego[ApuestaCompuesta] {
  override def jugar(apuesta: ApuestaCompuesta): Double = {

    }
  }
}

 */

/*
trait Resultado
case object Cruz extends Resultado
case object Cara extends Resultado
*/

trait Jugada[R](val _multiplicador: Double) {
  def dineroADevolver(resultado: , unMonto: Double): Double = {
    if (this.ganaste(resultado))
      unMonto * this.multiplicador
    else
      0
  }

  def multiplicador: Double = _multiplicador
  def ganaste (resultado: Object): Boolean
}

object caraCruz extends Juego{

  override val _jugadas: List[Jugada] = List(cara, cruz)

  override def ejecutar: Object = {
    val jugadasMezcladas = scala.util.Random.shuffle(this.jugadas)
    return jugadasMezcladas.head
  }


}

object cara extends Jugada(_multiplicador = 2) with Mismo
  /*
  override def ganaste(resultado: Object): Boolean = { // abstraer logica
    resultado.equals(this)
  }

   */


object cruz extends Jugada (_multiplicador = 2) with Mismo
  /*
  override def ganaste(resultado: Object): Boolean = {
    resultado.equals(this)
  }

   */

trait Mismo {
  def ganaste(resultado: Object): Boolean = {
    resultado.equals(this)
  }
}

class Jugador( val _dinero: Double) {

  var dinero : Double = _dinero

  def alcanzaElDinero(monto: Double) : Boolean ={
    this.dinero >= monto
  }

  def verificarMontoApostado(apuesta: Apuesta): Try[Unit] = Try {
     /* case simple: ApuestaSimple if alcanzaElDinero(simple.monto) =>
        this.dinero -= simple.monto

      case compuesta: ApuestaCompuesta if alcanzaElDinero(compuesta.montoTotal) =>
        this.dinero -= compuesta.montoTotal

      case _ => throw new IllegalArgumentException("Dinero insuficiente")


      */ // TODO CAMBIER TRY POR CATCH PORQUE UNIFICAMOS MONTO
  }

  def apostar(juego: Juego , apuesta: Apuesta ): Double = {
    verificarMontoApostado(apuesta)
    this.dinero += juego.jugar(apuesta)
    this.dinero
  }
}


object ruleta extends Juego {


}

object rojo extends Jugada(_multiplicador = 2) with Color {
  override def ganaste(resultado: Int): Boolean={
      true
  }


}
trait Color extends Paridad {
  def color (resultado: Object): Color {

  }

}
object negro extends Jugada(_multiplicador = 2) with Color
object par extends Jugada(_multiplicador = 2) with Paridad {
  override def ganaste(resultado: Int): Boolean ={
    this.esPar(resultado)
  }

}
trait Paridad {
  def esPar(resultado: Int): Boolean = {
    resultado != 0 && resultado % 2 == 0
  }

  def esImpar(resultado: Int) : Boolean ={
    !this.esPar(resultado)
  }
}
object impar extends Jugada(_multiplicador = 2) with Paridad {
  override def ganaste(resultado: Int): Boolean = {
    this.esImpar(resultado)
  }
}
object numero extends Jugada(_multiplicador = 36) with Mismo

class docena(val _numeroDeDocena: Int) extends Jugada (_multiplicador = 3){
  override def ganaste (resultado: Int) : Boolean = {
    ((1+12*(_numeroDeDocena-1)) to 12*_numeroDeDocena).contains(resultado)
  }
}

object primerDocena extends docena(1)
object segundaDocena extends docena(2)
object tercerDoncena extends docena(3)

