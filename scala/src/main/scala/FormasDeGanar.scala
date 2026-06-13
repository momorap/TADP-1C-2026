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
  def color(resultado: Int): Boolean = {
    true // TODO
  }
}
