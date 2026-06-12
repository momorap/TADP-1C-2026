sealed trait Sucesos[T]
case class SucesosEquiprobables[T](lista: List[T]) extends Sucesos[T]
case class SucesosAPonderar[T](lista: List[(T, Int)]) extends Sucesos[T]