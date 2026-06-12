
object distribucion {
  def asignarProbabilidades[T](sucesos: Sucesos[T]): List[(T, Double)] = {
    sucesos match {
     case sucesosE : SucesosEquiprobables[T] => // Funciona
        sucesosE.lista.map(s => (s, 100.0 / sucesosE.lista.length))
      case sucesosP : SucesosAPonderar[T] => // Funciona
        val suma = sucesosP.lista.map{ (_,peso) => peso }.sum
        sucesosP.lista.map { case (suceso, peso) => (suceso, peso * 100.0 / suma) }
    }
  }
}

