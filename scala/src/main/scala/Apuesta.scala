
sealed trait Apuesta {
  def monto : Double
}

case class ApuestaSimple(_jugada: Jugada, _unMonto: Double) extends Apuesta{
  override def monto: Double = _unMonto
  def jugada: Jugada = _jugada
}

case class ApuestaCompuesta (val _apuestas : List[ApuestaSimple]) extends Apuesta{
  def apuestasSimples : List[ApuestaSimple] = _apuestas
  override def monto: Double = {
    _apuestas.map(_.monto).sum

  }
}