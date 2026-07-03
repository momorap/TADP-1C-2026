sealed trait ApuestaJuego[T]
case class ApuestaJuegoSimple[T]( juego: Juego[T], apuesta: Apuesta[T]) extends ApuestaJuego[T] // el tipo no tiene que ser invariante => encontrar una forma de subtipar para que acepte los dos
// despues un try para covariante y contravariante => construccion y adjuncion tienen que ser siempre validas
// subtipado
case class ApuestaJuegoCompuesta(juegoApuesta: List[ApuestaJuegoSimple[_]]) extends ApuestaJuego[_]