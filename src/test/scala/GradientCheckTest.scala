import org.junit.Test
import org.junit.Assert.*
import scala.util.Random
import synapses.lib._

class GradientCheckTest:

  private val allowedErr = 1e-5

  private val inputValues = List(0.3, -0.2)

  private val expectedOutput = List(0.7, 0.2)

  private def seededWeightInitF(seed: Long): Int => Double =
    val rnd = new Random(seed)
    (_: Int) => 1.0 - 2.0 * rnd.nextDouble()

  private def numericGradient(net: Net): List[Double] =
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

  private def assertErrorsMatchNumericGradient(net: Net): Unit =
    val numeric = numericGradient(net)
    val serial = net.errors(inputValues, expectedOutput)
    val parallel = net.errors(inputValues, expectedOutput, inParallel = true)

    assertEquals(serial, parallel)
    numeric.zip(serial).foreach { case (expected, actual) =>
      assertEquals(expected, actual, allowedErr)
    }

  @Test def `errors match the numeric gradient for every activation`(): Unit =
    List(
      Fun.sigmoid,
      Fun.identity,
      Fun.tanh,
      Fun.leakyReLU
    ).zipWithIndex.foreach { case (activation, i) =>
      val net =
        Net(List(2, 3, 2, 2), _ => activation, seededWeightInitF(42L + i))
      assertErrorsMatchNumericGradient(net)
    }

  @Test def `errors match the numeric gradient for mixed activations`(): Unit =
    def activationF(layerIndex: Int): Fun =
      layerIndex % 4 match
        case 0 => Fun.sigmoid
        case 1 => Fun.identity
        case 2 => Fun.leakyReLU
        case _ => Fun.tanh

    val net = Net(List(2, 3, 3, 2), activationF, seededWeightInitF(42L))
    assertErrorsMatchNumericGradient(net)
