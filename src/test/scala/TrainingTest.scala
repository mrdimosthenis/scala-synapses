import org.junit.Test
import org.junit.Assert.*
import synapses.lib._

class TrainingTest:

  private val xorSamples = List(
    (List(0.0, 0.0), List(0.0)),
    (List(0.0, 1.0), List(1.0)),
    (List(1.0, 0.0), List(1.0)),
    (List(1.0, 1.0), List(0.0))
  )

  private def train(net: Net, learningRate: Double, epochs: Int): Net =
    (1 to epochs).foldLeft(net) { (acc, _) =>
      xorSamples.foldLeft(acc) { case (epochAcc, (xs, ys)) =>
        epochAcc.fit(learningRate, xs, ys)
      }
    }

  @Test def `xor is learned`(): Unit =
    val net = train(Net(List(2, 4, 1), 42L), learningRate = 0.5, epochs = 2000)

    val predictions = xorSamples.map { case (xs, _) => net.predict(xs).head }
    val expected = xorSamples.map(_._2.head)

    val mse = predictions
      .zip(expected)
      .map { case (prediction, value) => (prediction - value) * (prediction - value) }
      .sum / predictions.length

    assertTrue(s"expected XOR to converge, but MSE was $mse", mse < 0.01)
    predictions.zip(expected).foreach { case (prediction, value) =>
      assertEquals(value == 1.0, prediction >= 0.5)
    }

  @Test def `fit and parFit produce the same network`(): Unit =
    val net = Net(List(2, 4, 1), 42L)
    val inputValues = List(0.3, 0.7)
    val expectedOutput = List(0.9)

    val serial = net.fit(0.5, inputValues, expectedOutput)
    val parallel = net.parFit(0.5, inputValues, expectedOutput)

    assertEquals(serial, parallel)
