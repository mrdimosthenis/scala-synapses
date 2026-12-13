import org.junit.Test
import org.junit.Assert.*
import scala.io.Source
import scala.util.Random
import synapses.lib._

class CustomizedNetworkTest:

  val inputValues = List(1.0, 0.5625, 0.511111, 0.47619)

  val expectedOutput = List(0.4, 0.05, 0.2)

  val layers = List(4, 6, 8, 5, 3)

  def activationF(layerIndex: Int): Fun =
    layerIndex match
      case 0 => Fun.sigmoid
      case 1 => Fun.identity
      case 2 => Fun.leakyReLU
      case 3 => Fun.tanh

  val rnd = new Random(1000)

  def weightInitF(_layerIndex: Int): Double =
    1.0 - 2.0 * rnd.nextDouble()

  val justCreatedNet: Net =
    Net(layers, activationF, weightInitF)

  val justCreatedNetJson: String =
    justCreatedNet.json()

  @Test def `neural network of to json`(): Unit =
    val netJson = Net(justCreatedNetJson)
    assertEquals(
      netJson.json(),
      justCreatedNetJson
    )

  val jsonSource: Source = Source.fromFile("test-resources/network.json")

  val svgSource: Source = Source.fromFile("test-resources/drawing.svg")

  val neuralNetworkJson: String = jsonSource.getLines().mkString

  val neuralNetworkSvg: String = svgSource.getLines().mkString

  val neuralNetwork: Net =
    Net(neuralNetworkJson)

  val prediction: List[Double] =
    neuralNetwork.parPredict(inputValues)

  @Test def `neural network prediction`(): Unit =
    assertArrayEquals(
      Array(-0.013959435951885571, -0.16770539176070537, 0.6127887629040738),
      prediction.toArray,
      1e-9
    )

  val learningRate = 0.01

  @Test def `neural network normal errors`(): Unit =
    assertArrayEquals(
      Array(0.144957003040443, 0.11960218732357267, -0.020697751199962006, 0.16262549411136246),
      neuralNetwork.errors(inputValues, expectedOutput, true).toArray,
      1e-9
    )

  @Test def `neural network zero errors`(): Unit =
    assertArrayEquals(
      Array(0.0, 0.0, 0.0, 0.0),
      neuralNetwork.errors(inputValues, prediction, true).toArray,
      1e-9
    )

  val fitNet: Net =
    neuralNetwork.parFit(learningRate, inputValues, expectedOutput)

  @Test def `fit neural network prediction`(): Unit =
    assertArrayEquals(
      Array(0.042739578764603055, -0.1512597400936579, 0.563236321235935),
      fitNet.parPredict(inputValues).toArray,
      1e-9
    )

  @Test def `neural network svg`(): Unit =
    assertEquals(
      neuralNetworkSvg,
      neuralNetwork.svg()
    )

  jsonSource.close()

  svgSource.close()
