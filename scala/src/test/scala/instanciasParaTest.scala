// Apuestas de Moneda (Tipo explícito: ResultadoMoneda)
val apuestaCara: ApuestaSimple[ResultadoMoneda] = new ApuestaSimple(cara, 200)

// Apuestas de Ruleta (Tipo explícito: Int)
val apuestaRojo: ApuestaSimple[Int] = new ApuestaSimple(rojo, 200)
val apuestaImpar: ApuestaSimple[Int] = new ApuestaSimple(impar, 200)
val apuestaPar: ApuestaSimple[Int] = new ApuestaSimple(par, 200)
val apuestaPrimerDocena: ApuestaSimple[Int] = new ApuestaSimple(primerDocena, 200)
val apuestaSegundaDocena: ApuestaSimple[Int] = new ApuestaSimple(segundaDocena, 200)
val apuestaTercerDocena: ApuestaSimple[Int] = new ApuestaSimple(tercerDocena, 200)
val apuestaDeMuchaPlata: ApuestaSimple[Int] = new ApuestaSimple(rojo, 300)

// El jugador
val jugador = new Jugador(200)

// Apuesta Combinada (Ahora que ambas son ApuestaSimple[Int], compila perfectamente)
val apuestaCombinadaParDocena: ApuestaCompuesta[Int] = new ApuestaCompuesta(List(apuestaPar, apuestaPrimerDocena))

//Prueba para que falle
val apuestaParaFallar : ApuestaSimple[Int] = new ApuestaSimple(jugadaDePrueba,0)
val apuestaFallaCaraCruz: ApuestaSimple[ResultadoMoneda] = new ApuestaSimple(jugadaParaQueFalleCaraCruz,0)

//instancias de juegos

val caraCruzEquiprobable = new caraCruz(new SucesosEquiprobables(List(ResultadoCara,ResultadoCruz)))
val caraCruzPonderado = new caraCruz(new SucesosAPonderar(List((ResultadoCara,1),(ResultadoCruz,2))))
val numerosEquiprobables = List.range(0, 37)
val numerosPonderados = List(
  (0, 1), (1, 2), (2, 1), (3, 3), (4, 1), (5, 2),
  (6, 1), (7, 3), (8, 1), (9, 2), (10, 1), (11, 3),
  (12, 1), (13, 2), (14, 1), (15, 3), (16, 1), (17, 2),
  (18, 1), (19, 3), (20, 1), (21, 2), (22, 1), (23, 3),
  (24, 1), (25, 2), (26, 1), (27, 3), (28, 1), (29, 2),
  (30, 1), (31, 3), (32, 1), (33, 2), (34, 1), (35, 3),
  (36, 2)
)
val numerosPonderadosSiempreDos = List(
  (0, 0), (1, 0), (2, 10), (3, 0), (4, 0), (5, 0),
  (6, 0), (7, 0), (8, 0), (9, 0), (10, 0), (11, 0),
  (12, 0), (13, 0), (14, 0), (15, 0), (16, 0), (17, 0),
  (18, 0), (19, 0), (20, 0), (21, 0), (22, 0), (23, 0),
  (24, 0), (25, 0), (26, 0), (27, 0), (28, 0), (29, 0),
  (30, 0), (31, 0), (32, 0), (33, 0), (34, 0), (35, 0),
  (36, 0)
)

// 2 tiene peso 10, todos los otros 0
// Probabilidad del 2: 1000/1000 = 100%
val ruletaEquiprobable = new ruleta(new SucesosEquiprobables(numerosEquiprobables))
val ruletaPonderada = new ruleta(new SucesosAPonderar(numerosPonderados))
// apuesta al numero
val ruletaSiempreDos = new ruleta(new SucesosAPonderar(numerosPonderadosSiempreDos))
val apuestaDos: ApuestaSimple[Int] = new ApuestaSimple(apuestasAlNumero(2), 200)
val ruletaDos= new ApuestaJuegoSimple(ruletaSiempreDos,apuestaDos)
//apuesta al negro
val apuestaNegro: ApuestaSimple[Int] = new ApuestaSimple(negro, 200)
val ruletaNegro= new ApuestaJuegoSimple(ruletaSiempreDos,apuestaNegro)
//apuesta al rojo
val apuestaRojo2: ApuestaSimple[Int] = new ApuestaSimple(rojo, 200)
val ruletaNuncaRojo= new ApuestaJuegoSimple(ruletaSiempreDos,apuestaRojo2)

// apuestas - juego

val caraCruzApuestaFalla = new ApuestaJuegoSimple(caraCruzEquiprobable, apuestaFallaCaraCruz)

val caraCruzApuestaCara = new ApuestaJuegoSimple(caraCruzEquiprobable,apuestaCara)
//val ruletaEquiprobableApuestaCara = new ApuestaJuegoSimple(ruletaEquiprobable, apuestaCara)
val ruletaEquiprobableFallar = new ApuestaJuegoSimple(ruletaEquiprobable,apuestaParaFallar)
val ruletaEquiprobablePar = new ApuestaJuegoSimple(ruletaEquiprobable,apuestaPar)
val ruletaEquiprobableImpar = new ApuestaJuegoSimple(ruletaEquiprobable,apuestaImpar)
val ruletaEquiprobablePrimerDocena = new ApuestaJuegoSimple(ruletaEquiprobable,apuestaPrimerDocena)
val ruletaEquiprobableParPrimerDocena =  new ApuestaJuegoSimple(ruletaEquiprobable,apuestaCombinadaParDocena)

val caraCruzPonderadoSiempreCara = new caraCruz(new SucesosAPonderar(List((ResultadoCara,1),(ResultadoCruz,0))))
val apuestaCruz: ApuestaSimple[ResultadoMoneda] = new ApuestaSimple(cruz, 450)
val apuestaCruzSiemprePierde = new ApuestaJuegoSimple(caraCruzPonderadoSiempreCara,apuestaCruz)
val apuestaCaraSiempreGana = new ApuestaJuegoSimple(caraCruzPonderadoSiempreCara,apuestaCara)
// jugador apuestas sucesivas

val jugadorSucesivo = new Jugador(200)
val apuestaCompuesta = new ApuestaJuegoCompuesta(List(ruletaEquiprobablePar,caraCruzApuestaCara))
val jugadorSucesivo2 = new Jugador(200)
val apuestaCompuesta2  = new ApuestaJuegoCompuesta(List(apuestaCaraSiempreGana,apuestaCruzSiemprePierde,apuestaCaraSiempreGana))

//jugados juegos sucesivos distribucion

val jugadorDistribucion = new Jugador(100)
val apuestaCruzDistribucion: ApuestaSimple[ResultadoMoneda] = new ApuestaSimple(cruz, 70)
val apuestaImparDistribucion: ApuestaSimple[Int] = new ApuestaSimple(impar, 60)
val apuestaCaraCruzDist = new ApuestaJuegoSimple(caraCruzEquiprobable,apuestaCruzDistribucion)
val ruletaJuego =  new ApuestaJuegoSimple(ruletaEquiprobable,apuestaImparDistribucion)
val apuestaCompuestaDist = new ApuestaJuegoCompuesta(List(apuestaCaraCruzDist,ruletaJuego))

//Tipos de jugadores
val jugadorRacional = new JugadorRacional(100)
val jugadorArriesgado = new JugadorArriesgado(100)
val jugadorCauto = new JugadorCauto(100)



val apuestaCara2 = new ApuestaSimple(cara, 90)
val apuestaPar2 = new ApuestaSimple(par, 20)

val juego1 = new ApuestaJuegoSimple(caraCruzEquiprobable, apuestaCara2)
val juego2 = new ApuestaJuegoSimple(ruletaEquiprobable, apuestaPar2)

val compuesta = new ApuestaJuegoCompuesta(List(juego1, juego2))
object Criterio {
  def menorProbPerder(corroborar1: List[(Double, Double)], corroborar2: List[(Double, Double)]): Boolean = {
    val list1 = corroborar1.foldLeft(0.0) { case (acum, (ganancia, probabilidad)) =>
      if (ganancia >= 0)
        probabilidad +acum
      else
        acum
    }
    val list2 = corroborar2.foldLeft(0.0) { case (acum, (ganancia, probabilidad)) =>
      if (ganancia >= 0)
        probabilidad +acum
      else
        acum
    }
    list1 > list2
  }

  def mayorProbPerder(corroborar1: List[(Double, Double)], corroborar2: List[(Double, Double)]): Boolean = {
    val list1 = corroborar1.foldLeft(0.0) { case (acum, (ganancia, probabilidad)) =>
      if (ganancia < 0)
        probabilidad + acum
      else
        acum
    }
    val list2 = corroborar2.foldLeft(0.0) { case (acum, (ganancia, probabilidad)) =>
      if (ganancia < 0)
        probabilidad + acum
      else
        acum
    }
    list1 > list2
  }
}
val jugadorOriginal = new JugadorOriginal(100,Criterio.menorProbPerder)
val jugadorTonto = new JugadorOriginal(100,Criterio.mayorProbPerder)