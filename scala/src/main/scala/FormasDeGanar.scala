trait Mismo[T](val valorEsperado: T) {
  def ganaste(resultado: T): Boolean = {
    resultado == valorEsperado
  }
}

trait Paridad {
  def esPar(resultado: Int): Boolean = {
    resultado != 0 && resultado % 2 == 0
  }

  def esImpar(resultado: Int): Boolean = {
    !this.esPar(resultado)
  }
}

trait Color extends Paridad {
  def esRojo(resultado: Int): Boolean = {
    !List(0, 10, 28).contains(resultado) &&
      ((this.esImpar(novenos.numeroNoveno(resultado)) && this.esImpar(resultado))
        || (this.esPar(novenos.numeroNoveno(resultado)) && this.esPar(resultado)) )
  }

  def esNegro(resultado: Int): Boolean = {
    resultado!=0 && !this.esRojo(resultado)
  }
}
