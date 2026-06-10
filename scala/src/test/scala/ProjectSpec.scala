import org.scalatest.matchers.should.Matchers._
import org.scalatest.freespec.{AnyFreeSpec}

class ProjectSpec extends AnyFreeSpec {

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

  "Prueba Cara-Cruz"-{
    "Si apuesto cara con 200 pesos deberia terminar con 400 o 0" in{
      val apuesta = new Apuesta(cara,200)
      CaraCruz.jugar(apuesta) should(be(0) or be(400))
    }
  }
}
