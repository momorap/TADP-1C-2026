  trait Jugada[T](val _multiplicador: Double) {
  def dineroADevolver(resultado: T, unMonto: Double): Double = {
    if (this.ganaste(resultado))
      unMonto * this.multiplicador
    else
      0
  }
    def multiplicador: Double = _multiplicador
    def ganaste (resultado: T): Boolean
  }

  object cara extends Jugada[ResultadoMoneda](_multiplicador = 2) with Mismo[ResultadoMoneda](ResultadoCara)

  object cruz extends Jugada[ResultadoMoneda](_multiplicador = 2) with Mismo[ResultadoMoneda](ResultadoCruz)



  object par extends Jugada[Int](_multiplicador = 2) with Paridad {
      override def ganaste(resultado: Int): Boolean = {
        this.esPar(resultado)
      }
    }

  object impar extends Jugada[Int](_multiplicador = 2) with Paridad {
      override def ganaste(resultado: Int): Boolean = {
        this.esImpar(resultado)
      }
    }

  /*
  object jugarNumero extends Jugada[Int](_multiplicador = 36) with Mismo[Int](){
    // TODO
  }
 requiere
   */

  object jugadaDePrueba extends Jugada[Int](_multiplicador = 0){
      override def ganaste(resultado: Int): Boolean = {
        false
      }
    }

  object jugadaParaQueFalleCaraCruz extends Jugada[ResultadoMoneda](_multiplicador = 0) with Mismo[ResultadoMoneda](ResultadoCara)

    // Clase genérica para poder apostar a cualquier número de ruleta usando tu trait Mismo

  class ApuestaAlNumero(numero: Int) extends Jugada[Int](_multiplicador = 36) with Mismo[Int](numero)

  class docena(val _numeroDeDocena: Int) extends Jugada[Int](_multiplicador = 3) {
      override def ganaste(resultado: Int): Boolean = {
        ((1 + 12 * (_numeroDeDocena - 1)) to 12 * _numeroDeDocena).contains(resultado)
      }
    }

  object primerDocena extends docena(1)
  object segundaDocena extends docena(2)
  object tercerDocena extends docena(3)

  object novenos  {
   def numeroNoveno(resultado: Int): Int = {
     ((resultado - 1) / 9) + 1
    }
  }

  object rojo extends Jugada[Int](_multiplicador = 2) with Color {
    override def ganaste(resultado: Int): Boolean ={
      this.esRojo(resultado)
    }
  }
  object negro extends Jugada[Int](_multiplicador = 2) with Color {
    override def ganaste(resultado: Int): Boolean = {
      this.esNegro(resultado)
    }
  }




  val apuestasAlNumero: List[ApuestaAlNumero] =
    (0 to 36).map(numero => new ApuestaAlNumero(numero)).toList
