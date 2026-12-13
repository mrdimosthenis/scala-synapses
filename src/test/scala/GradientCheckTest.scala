import org.junit.Test
import org.junit.Assert.*
import synapses.lib._

class GradientCheckTest:

  private val allowedErr = 1e-5

  private def numericGradient(net: Net,
                              inputValues: List[Double],
                              expectedOutput: List[Double]): List[Double] =
    val h = 1e-6
    def loss(xs: List[Double]): Double =
      net.predict(xs)
        .zip(expectedOutput)
        .map { case (yHat, y) => 0.5 * (yHat - y) * (yHat - y) }
        .sum
    inputValues.indices.map { i =>
      val increased = inputValues.updated(i, inputValues(i) + h)
      val decreased = inputValues.updated(i, inputValues(i) - h)
      (loss(increased) - loss(decreased)) / (2.0 * h)
    }.toList

  @Test def `deep network errors match the numeric gradient of the loss`(): Unit =
    val net = Net(List(2, 3, 2, 2), 42L)
    val inputValues = List(0.3, -0.2)
    val expectedOutput = List(0.7, 0.2)

    val numeric = numericGradient(net, inputValues, expectedOutput)
    val serial = net.errors(inputValues, expectedOutput)
    val parallel = net.errors(inputValues, expectedOutput, inParallel = true)

    numeric.zip(serial).foreach { case (expected, actual) =>
      assertEquals(expected, actual, allowedErr)
    }
    assertEquals(serial, parallel)
