import org.scalatest.matchers.should.Matchers._
import org.scalatest.freespec.{AnyFreeSpec}
import org.scalatest.BeforeAndAfterEach
class ProjectSpec extends AnyFreeSpec with org.scalatest.matchers.should.Matchers with BeforeAndAfterEach{

  "Este proyecto" - {

    "cuando está correctamente configurado" - {
      "debería resolver las dependencias y pasar este test" in {
        Prueba.materia shouldBe "tadp"
      }
    }

  }

  /*"Prueba cara"-{
    "Si sale cara y apuesto 200 deberia devolver 400" in {
      cara.dineroADevolver("Cara", 200) shouldBe 400
    }
    "Si sale cruz y apuesto 200 deberia devolver 400" in {
      cara.dineroADevolver("Cruz", 200) shouldBe 0
    }
  }

  "Prueba cruz"-{
    "Si sale cruz y apuesto 200 deberia devolver 400" in {
      cruz.dineroADevolver("Cruz", 200) shouldBe 400
    }

    "Si sale cara deberia devolver siempre 0" in {
      cruz.dineroADevolver("Cara", 200) shouldBe 0
    }
  }*/

  override def beforeEach(): Unit = {
    jugador.dinero = 200.0 // Resetea el dinero a 200 antes de CADA test individual ("in")
  }

  "Prueba Cara-Cruz"-{
    "Si apuesto cara con 200 pesos deberia terminar con 400 o 0" in{
      caraCruz.jugar(apuestaCara) should(be(0) or be(400))
    }

    "Si apuesto rojo en cara cruz debería lanzar una excepción" in{
      assertThrows[IllegalArgumentException] {
        caraCruz.jugar(apuestaRojo)
      }
    }
  }

  "Prueba Cara-Cruz con un jugador real"-{
    jugador.apostar(caraCruz,apuestaCara)
    info(s"El dinero del jugador tras la apuesta es: ${jugador.dinero}")
    jugador.dinero should(be(0) or be(400))
  }

  "Prueba jugadas de ruleta por separado"-{
      "Si apuesto par puedo duplicar o perder" in{
        jugador.apostar(ruleta,apuestaPar)
        info(s"El dinero del jugador tras la apuesta es: ${jugador.dinero}")
        jugador.dinero should(be(0) or be(400))
      }
      "Lo mismo para el impar" in{
        jugador.apostar(ruleta,apuestaImpar)
        info(s"El dinero del jugador tras la apuesta es: ${jugador.dinero}")
        jugador.dinero should(be(0) or be(400))
    }
      "Si apuesto a una docena cualquiera triplico o pierdo todo" in{
       jugador.apostar(ruleta,apuestaPrimerDocena)
       jugador.dinero should(be(0) or be(600))
    }
  }

  "Prueba de apuesta combinada con par y una docena" in{
    jugador.dinero = 400
    jugador.apostar(ruleta,apuestaCombinadaParDocena)
    jugador.dinero should(be(200) or be(600) or be(0) or be(400) or be(1000))
  }

  "Si apuesto cruz en la ruleta no me deberia dejar" in{
    assertThrows[IllegalArgumentException] {
      jugador.apostar(ruleta,apuestaCara)
    }
  }}

