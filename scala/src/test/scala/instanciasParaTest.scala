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
val ruletaEquiprobable = new ruleta(new SucesosEquiprobables(numerosEquiprobables))
val ruletaPonderada = new ruleta(new SucesosAPonderar(numerosPonderados))