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