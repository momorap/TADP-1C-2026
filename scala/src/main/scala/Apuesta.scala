
sealed trait Apuesta[T] {
  def monto: Double
}

// Ahora sí, introducimos [T] en la case class para que 'Jugada[T]' sea válida
case class ApuestaSimple[T](jugada: Jugada[T], monto: Double) extends Apuesta[T]

// La apuesta compuesta también recibe [T] para asegurar que todas las
// apuestas simples de la lista sean del mismo tipo de juego (ej. todas de Ruleta)
case class ApuestaCompuesta[T](apuestasSimples: List[ApuestaSimple[T]]) extends Apuesta[T] {
  override def monto: Double = apuestasSimples.map(_.monto).sum
}