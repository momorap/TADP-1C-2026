sealed trait ApuestaJuego[T]
case class ApuestaJuegoSimple[T]( juego: Juego[T], apuesta: Apuesta[T]) extends ApuestaJuego[T]
case class ApuestaJuegoCompuesta(juegoApuesta: List[ApuestaJuegoSimple[_]]) extends ApuestaJuego[_]