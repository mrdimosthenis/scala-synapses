import org.junit.Test
import org.junit.Assert.*
import synapses.lib._

class SeedDeterminismTest:

  private val layerSizes = List(4, 15, 10, 3)

  private val inputValues = List(0.1, 0.2, 0.3, 0.4)

  private val seed = 1000L

  @Test def `seeded predictions do not depend on access order`(): Unit =
    val reference = Net(layerSizes, seed).predict(inputValues)

    val jsonFirst = Net(layerSizes, seed)
    val json = jsonFirst.json()
    assertEquals(reference, jsonFirst.predict(inputValues))
    assertEquals(reference, Net(json).predict(inputValues))

    (1 to 5).foreach { _ =>
      assertEquals(reference, Net(layerSizes, seed).parPredict(inputValues))
    }

  @Test def `same seed produces the same network`(): Unit =
    assertEquals(
      Net(layerSizes, seed).json(),
      Net(layerSizes, seed).json()
    )
