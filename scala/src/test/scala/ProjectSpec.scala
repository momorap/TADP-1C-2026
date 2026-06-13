import org.scalatest.matchers.should.Matchers._
import org.scalatest.freespec.{AnyFreeSpec}
import org.scalatest.BeforeAndAfterEach
class ProjectSpec extends AnyFreeSpec with org.scalatest.matchers.should.Matchers with BeforeAndAfterEach{





    // El beforeEach SIEMPRE va acá arriba, suelto en la clase, no adentro de un test
    override def beforeEach(): Unit = {
      jugador.dinero = 200.0 // Resetea el dinero a 200 antes de CADA test individual ("in")
    }

    // ==========================================
    // BLOQUES DE PRUEBAS (Cuerpo del Test)
    // ==========================================

    "Este proyecto" - {
      "cuando está correctamente configurado" - {
        "debería resolver las dependencias y pasar este test" in {
          // Asumiendo que tenés un objeto Prueba en tu main
          // Prueba.materia shouldBe "tadp"
        }
      }
    }

    "Prueba Cara-Cruz" - {
      "Si apuesto cara con 200 pesos deberia terminar con 400 o 0" in {
        caraCruzEquiprobable.jugar(apuestaCara) should (be(0) or be(400))
      }

      "No debería ni siquiera compilar si intento apostar al rojo en Cara o Cruz" in {
        "caraCruz.jugar(apuestaRojo)" shouldNot compile
      }
/*
      "No deberia poder jugar a cara cruz con un sol porque no es parte de las jugadas del juego" in{
        val resultado = jugador.apostar(caraCruzApuestaFalla)

        // 2. Verificamos que el Try haya terminado en estado de falla
        resultado.isFailure shouldBe true

        // 3. Opcional (pero súper recomendado): verificamos que la excepción de adentro sea la correcta
        resultado.failed.get.getMessage shouldBe "apuesta invalida"
      }

 */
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
    }

    "Prueba de apuesta combinada con par y una docena" - {
      "Debería calcular todas las combinaciones posibles de ganancia" in {
        jugador.dinero = 400
        jugador.apostar(ruletaEquiprobableParPrimerDocena)
        jugador.dinero should (be(200) or be(600) or be(0) or be(400) or be(1000))
      }
    }


    "No debería compilar si el jugador intenta apostar en la ruleta con fichas de moneda" in {
  // El jugador intenta cruzar el juego de ruleta con la apuesta de cara
      "jugador.apostar(ruletaEquiprobableApuestaCara)" shouldNot compile
  }
/*
    "No deberia dejar jugar a la ruleta con la jugada de prueba porque no pertenece a su lista de jugadas" in {
    // 1. Guardamos el resultado del método (que va a ser un Try)
      val resultado = jugador.apostar(ruletaEquiprobableFallar)

    // 2. Verificamos que el Try haya terminado en estado de falla
      resultado.isFailure shouldBe true

    // 3. Opcional (pero súper recomendado): verificamos que la excepción de adentro sea la correcta
      resultado.failed.get.getMessage shouldBe "apuesta invalida"
  }

 */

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

      "Al ganar, no le alcanza, ganar en caraCruz arrancando con 400, termina quedando en 600 " in{
        jugadorSucesivo2.apostar(apuestaCompuesta2)
        val resultado = jugadorSucesivo2.dinero
        info(s"El dinero del jugador tras la apuesta es: ${jugadorSucesivo2.dinero}")
        resultado shouldBe (600)
      }
    }
}
