
sealed trait Apuesta[T] {
  def monto: Double
}


case class ApuestaSimple[T](jugada: Jugada[T], monto: Double) extends Apuesta[T]


case class ApuestaCompuesta[T](apuestasSimples: List[ApuestaSimple[T]]) extends Apuesta[T] {
  override def monto: Double = apuestasSimples.map(_.monto).sum
}