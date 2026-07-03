import org.scalatest.matchers.should.Matchers._
import org.scalatest.freespec.{AnyFreeSpec}
import org.scalatest.BeforeAndAfterEach
class ProjectSpec extends AnyFreeSpec with org.scalatest.matchers.should.Matchers with BeforeAndAfterEach{

    override def beforeEach(): Unit = {
      jugador.dinero = 200.0 // Resetea el dinero a 200 antes de cada test individual ("in")
    }

    // ==========================================
    // BLOQUES DE PRUEBAS (Cuerpo del Test)
    // ==========================================



    "Prueba Cara-Cruz" - {
      "Si apuesto cara con 200 pesos deberia terminar con 400 o 0" in {
        caraCruzEquiprobable.jugar(apuestaCara) should (be(0) or be(400))
      }

      "No debería ni siquiera compilar si intento apostar al rojo en Cara o Cruz" in {
        "caraCruz.jugar(apuestaRojo)" shouldNot compile
      }

      "No deberia poder jugar a cara cruz con un sol porque no es parte de las jugadas del juego" in{
        val resultado = jugador.apostar(caraCruzApuestaFalla)

        resultado.isFailure shouldBe true

        resultado.failed.get.getMessage shouldBe "apuesta invalida"
      }
    }



    "Prueba Cara-Cruz con un jugador real" - {
      "Debería actualizar el dinero correctamente" in {
        jugador.apostar(caraCruzApuestaCara)
        info(s"El dinero del jugador tras la apuesta es: ${jugador.dinero}")
        jugador.dinero should (be(0) or be(400))
      }
    }
    "Prueba Cara-Cruz equiprobable distribucion" - {
      "Cara y Cruz son 50/50" in {
        val resultados = distribucion.asignarProbabilidades[ResultadoMoneda](caraCruzEquiprobable.sucesos)
        resultados.head shouldBe ((ResultadoCara, 50.0))
        resultados.last shouldBe((ResultadoCruz, 50.0))
      }
    }

    "Prueba Cara-Cruz distribucion ponderada"-{
      "Cara es 33.33 y Cruz es 66.66" in{
        val resultados = distribucion.asignarProbabilidades[ResultadoMoneda](caraCruzPonderado.sucesos)
        resultados.head._1 shouldBe ( ResultadoCara)
        resultados.head._2 shouldBe ( 33.33 +- 0.1 )
        resultados.last._1 shouldBe (ResultadoCruz)
        resultados.last._2 shouldBe (66.66 +- 0.1)
      }

    }
    "CaraCruz ponderado" -{
      "Si apuesto cara con 200 pesos deberia terminar con 400 o 0 " in {
        caraCruzPonderado.jugar(apuestaCara) should (be(0) or be(400))
      }
    }

    "Prueba jugadas de ruleta por separado" - {
      "Si apuesto par puedo duplicar o perder" in {
        jugador.apostar(ruletaEquiprobablePar)
        info(s"El dinero del jugador tras la apuesta es: ${jugador.dinero}")
        jugador.dinero should (be(0) or be(400))
      }

      "Lo mismo para el impar" in {
        jugador.apostar(ruletaEquiprobableImpar)
        info(s"El dinero del jugador tras la apuesta es: ${jugador.dinero}")
        jugador.dinero should (be(0) or be(400))
      }

      "Si apuesto a una docena cualquiera triplico o pierdo todo" in {
        jugador.apostar(ruletaEquiprobablePrimerDocena)
        jugador.dinero should (be(0) or be(600))
      }

      "Si apuesto al dos con una ruleta trucada para que siempre salga ese numero multiplico por 36 lo apostado" in{
        jugador.apostar(ruletaDos)
        jugador.dinero.shouldBe(7200)
      }
      "Si apuesto al negro con una ruleta trucada para que siempre salga ese ese color multiplico por 2 lo apostado" in {
        jugador.apostar(ruletaNegro)
        jugador.dinero.shouldBe(400)
      }

      "Si apuesto al rojo con una ruleta trucada para que salga siempre negro pierdo todo" in {
        jugador.apostar(ruletaNuncaRojo)
        jugador.dinero.shouldBe(0)
      }
    }

    "Prueba de apuesta combinada con par y una docena" - {
      "Debería calcular todas las combinaciones posibles de ganancia" in {
        jugador.dinero = 400
        jugador.apostar(ruletaEquiprobableParPrimerDocena)
        jugador.dinero should (be(200) or be(600) or be(0) or be(400) or be(1000))
      }
    }


    "No debería compilar si el jugador intenta apostar en la ruleta con fichas de moneda" in {

      "jugador.apostar(ruletaEquiprobableApuestaCara)" shouldNot compile
  }

    "No deberia dejar jugar a la ruleta con la jugada de prueba porque no pertenece a su lista de jugadas" in {

      val resultado = jugador.apostar(ruletaEquiprobableFallar)
      // definir una cota para que funcione, por el compilador que no son exactamente del mismo tipo
      // buscar por subtipado

      resultado.isFailure shouldBe true

      resultado.failed.get.getMessage shouldBe "apuesta invalida"
  }


    "Prueba ruleta distribucion ponderada" - {
      " 0 es 1.54 y Cruz es 3.08" in {
        val resultados = distribucion.asignarProbabilidades[Int](ruletaPonderada.sucesos)
        resultados.head._1 shouldBe (0)
        resultados.head._2 shouldBe (1.54 +- 0.1)
        resultados.last._1 shouldBe (36)
        resultados.last._2 shouldBe (3.08 +- 0.1)
      }
    }
    "Prueba distribuciones de ganancias" -{
      "Prueba distribucion de ganancias CaraCruzEquiprobable " in {
        val resultado = caraCruzEquiprobable.distribucionDeGanancias(apuestaCara)
        resultado.head._1 shouldBe (400)
        resultado.head._2 shouldBe (50)
        resultado.last._1 shouldBe (0)
        resultado.last._2 shouldBe (50)
      }
      "Prueba distribucion de ganancias CaraCruzPonderado " in {
        val resultado = caraCruzPonderado.distribucionDeGanancias(apuestaCara)
        resultado.head._1 shouldBe (400)
        resultado.head._2 shouldBe (33.33 +- 0.1)
        resultado.last._1 shouldBe (0)
        resultado.last._2 shouldBe (66.66 +- 0.1)
      }
      "Prueba distribucion de ganancias RuletaEquiprobable" in {
        val resultado = ruletaEquiprobable.distribucionDeGanancias(apuestaPrimerDocena)
        resultado.head._1 shouldBe (600)
        resultado.head._2 shouldBe (32.43 +- 0.1)
        resultado.last._1 shouldBe (0)
        resultado.last._2 shouldBe (67.56 +- 0.1)
      }
    }

    "Prueba jugador sucesivo" -{
      "Al jugar dos juegos se puede perder el primero y quedar en 0, ganar uno y perder el otro y quedar en 200, o ganar los dos y quedar en 600" in{
        jugadorSucesivo.apostar(apuestaCompuesta)
        val resultado = jugadorSucesivo.dinero
        info(s"El dinero del jugador tras la apuesta es: ${jugadorSucesivo.dinero}")
        resultado should(be(0) or be(200) or be(600))
      }

      "Al ganar, no le alcanza, ganar en caraCruz arrancando con 400, termina quedando en 600 " in {
        jugadorSucesivo2.apostar(apuestaCompuesta2)
        val resultado = jugadorSucesivo2.dinero
        info(s"El dinero del jugador tras la apuesta es: ${resultado}")
        resultado shouldBe (600)
      }
    }

    "Prueba distribucion apuesta compuesta" - {
      "distribucion compuesta en ruleta" in {
        val resultado = ruletaEquiprobable.distribucionDeGanancias(apuestaCombinadaParDocena)
        info(s"Las combinaciones son: ${resultado}")
        resultado.head._1 shouldBe (1000)
        resultado.head._2 shouldBe (0.15 +- 0.01)
        resultado.last._1 shouldBe (0)
        resultado.last._2 shouldBe (0.34 +- 0.01)
      }
    }
    "Prueba distribucion juegos sucesivos" - {
      "distribucion sucesicvos probando" in {
        val resultado = jugadorDistribucion.distribucionApuesta(apuestaCompuestaDist)
        info(s"Las combinaciones son: ${resultado}")
        resultado.head.head._1 shouldBe (130)
        resultado.head.head._2 shouldBe (0.25 +- 0.01)
        resultado.head.last._1 shouldBe (-70)
        resultado.head.last._2 shouldBe (0.5 +- 0.01)
        resultado.last.last._1 shouldBe (-60)
        resultado.last.last._2 shouldBe (0.48 +- 0.01)
        resultado.last.head._1 shouldBe (130)
        resultado.last.head._2 shouldBe (0.25 +- 0.01)

      }
    }

    "Prueba jugador tipos"-{

      "Con el caso anterior, el jugador racional deberia elegir la combinacion 2" in {
        val resultado = jugadorRacional.elegirCombinacionJuego(apuestaCompuestaDist)
        info(s"Puntaje Permutación 1: -0.81 ")
        info(s"Puntaje Permutación 2: -1.62 ")
        info(s"La combinacion es: ${resultado}")
        resultado.last._1 shouldBe (-60)
        resultado.last._2 shouldBe (0.48 +- 0.01)
        resultado.head._1 shouldBe (130)
        resultado.head._2 shouldBe (0.25 +- 0.01)
      }

      "jugador arriesgado" in {
        val resultado = jugadorArriesgado.elegirCombinacionJuego(apuestaCompuestaDist)
        info(s"La combinacion es: ${resultado}")
        resultado.last._1 shouldBe (-70)
        resultado.last._2 shouldBe (0.5 +- 0.01)
        resultado.head._1 shouldBe (130)
        resultado.head._2 shouldBe (0.25 +- 0.01)
      }

      "jugador cauto" in {
        val resultado = jugadorCauto.elegirCombinacionJuego(compuesta)
        info(s"La combinacion es: ${resultado}")
        resultado.last._1 shouldBe (-90)
        resultado.last._2 shouldBe (0.5 +- 0.01)
      }
      "jugador original" in {
        val resultado = jugadorOriginal.elegirCombinacionJuego(compuesta)
        info(s"La combinacion es: ${resultado}")
        resultado.last._1 shouldBe (-90)
        resultado.last._2 shouldBe (0.5 +- 0.01)
      }
      "jugador original tonto" in {
        val resultado = jugadorTonto.elegirCombinacionJuego(compuesta)
        info(s"La combinacion es: ${resultado}")
        resultado.last._1 shouldBe (-20)
        resultado.last._2 shouldBe (0.51 +- 0.01)
      }

    }
}
