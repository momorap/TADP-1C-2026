import scala.util.{Try, Success, Failure}

trait Juego[T] {



  def _jugadas: List[Jugada[T]]

  def jugadas: List[Jugada[T]] = _jugadas

  //def jugar (apuesta:A): Double
  def ejecutar: T

  def jugadaValida(jugada: Jugada[_]): Boolean = {
    if (jugadas.contains(jugada)) { // TODO REVISAR SI NO SE PUEDE HACER CON MONADAS
      true
    } else {
      throw IllegalArgumentException("apuesta invalida")
    }
  }

  /*def jugar(apuesta: Apuesta): Double = {
    apuesta match {
      case  simple: ApuestaSimple =>
        this.jugadaValida(simple.jugada)
        val resultado = this.ejecutar.asInstanceOf[Jugada[T]]
        return simple.jugada.dineroADevolver(resultado, simple.monto)

      case compuesta:  ApuestaCompuesta =>
        val resultado = this.ejecutar
        compuesta.apuestasSimples.foldLeft(0.0) { (plataAcumulada, apuestaIndividual) =>
          this.jugadaValida(apuestaIndividual.jugada).asInstanceOf[Jugada[T]]
          val plataGanada = apuestaIndividual.jugada.dineroADevolver(resultado, apuestaIndividual.monto)
          plataAcumulada + plataGanada
        }
    }
  }*/

  def jugar(apuesta: Apuesta): Double = {
    apuesta match {
      // Al poner (jugadaGenerica, monto) abrimos la case class
      case ApuestaSimple(jugadaGenerica, monto) =>
        // Forzamos a que la jugada extraída se trate como Jugada[T]
        val jugadaEspecifica = jugadaGenerica.asInstanceOf[Jugada[T]]

        this.jugadaValida(jugadaEspecifica)
        val resultado = this.ejecutar

        // ¡Usamos 'jugadaEspecifica' directamente! Ahora sí compila.
        jugadaEspecifica.dineroADevolver(resultado, monto)

      case ApuestaCompuesta(listaApuestas) =>
        val resultado = this.ejecutar
        listaApuestas.foldLeft(0.0) { (plataAcumulada, apuestaIndividual) =>
          // Hacemos exactamente lo mismo para cada una abriendo su constructor
          val ApuestaSimple(jugadaGenerica, monto) = apuestaIndividual
          val jugadaEspecifica = jugadaGenerica.asInstanceOf[Jugada[T]]

          this.jugadaValida(jugadaEspecifica)

          val plataGanada = jugadaEspecifica.dineroADevolver(resultado, monto)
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

trait Jugada[T](val _multiplicador: Double) {
  type ResultadoEsperado

  def dineroADevolver(resultado: T , unMonto: Double): Double = {
    if (this.ganaste(resultado))
      unMonto * this.multiplicador
    else
      0
  }

  def multiplicador: Double = _multiplicador
  def ganaste (resultado: T): Boolean
}

object caraCruz extends Juego[Object]{

  override val _jugadas: List[Jugada[Object]] = List(cara, cruz)

  override def ejecutar: Object = {
    val jugadasMezcladas = scala.util.Random.shuffle(this.jugadas)
     jugadasMezcladas.head
  }
}

object ruleta extends Juego[Int] {
  override val _jugadas: List[Jugada[Int]] = List(par, impar, numero, primerDocena, segundaDocena, tercerDocena) //TODO rojo y negro

  override def ejecutar: Int = {
    scala.util.Random.shuffle(0 to 36).head
  }
}

object cara extends Jugada[Object](_multiplicador = 2) with Mismo[Object]


  /*
  override def ganaste(resultado: Object): Boolean = { // abstraer logica
    resultado.equals(this)
  }

   */


object cruz extends Jugada[Object](_multiplicador = 2) with Mismo[Object]
  /*
  override def ganaste(resultado: Object): Boolean = {
    resultado.equals(this)
  }

*/

trait Mismo[T] {
  def ganaste(resultado: T): Boolean = {
    resultado == this
  }
}

class Jugador(_dinero: Double) {

  var dinero : Double = _dinero

  def alcanzaElDinero(monto: Double) : Boolean ={
    this.dinero >= monto
  }

  def verificarMontoApostado(apuesta: Apuesta): Try[Unit] = {
    try {
      if (this.alcanzaElDinero(apuesta.monto)) {
        Success(()) // Todo bien, devuelve Unit envuelto en Success
      } else {
        // Lanzamos la excepción para forzar la entrada al catch
        throw new Exception("No tienes dinero suficiente para esta apuesta.")
      }
    } catch {
      case e: Exception => Failure(e) // Aquí sí entra y captura el error
    }
  }

  def apostar(juego: Juego[_] , apuesta: Apuesta ): Double = {
    verificarMontoApostado(apuesta)
    this.dinero-=apuesta.monto
    this.dinero += juego.jugar(apuesta)
    this.dinero
  }
}




object rojo extends Jugada[Int](_multiplicador = 2) with Color {
  override def ganaste(resultado: Int): Boolean={
      true
  }


}
trait Color extends Paridad {
  def color (resultado: Object): Boolean ={
    true
  }

}
object negro extends Jugada[Int](_multiplicador = 2) with Color {
  override def ganaste(resultado: Int): Boolean={
    true
  }
}

object par extends Jugada[Int](_multiplicador = 2) with Paridad{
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

object impar extends Jugada[Int](_multiplicador = 2) with Paridad {
  override def ganaste(resultado: Int): Boolean = {
    this.esImpar(resultado)
  }
}
object numero extends Jugada[Int](_multiplicador = 36) with Mismo[Int]{

}

class docena(val _numeroDeDocena: Int) extends Jugada[Int](_multiplicador = 3){
  override def ganaste (resultado: Int) : Boolean = {
    ((1+12*(_numeroDeDocena-1)) to 12*_numeroDeDocena).contains(resultado)
  }
}

object primerDocena extends docena(1)
object segundaDocena extends docena(2)
object tercerDocena extends docena(3)

