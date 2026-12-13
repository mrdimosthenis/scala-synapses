import org.junit.{Ignore, Test}
import org.junit.Assert.*
import scala.util.Random
import synapses.lib._

class HeavyLoadExperiment:

  private val rnd = new Random(1000)

  private val firstLayerSize = 200

  private val lastLayerSize = 2

  private val layers = List(firstLayerSize, 300, 100, 10, lastLayerSize)

  private def activationF(layerIndex: Int): Fun =
    layerIndex match
      case 0 => Fun.sigmoid
      case 1 => Fun.tanh
      case 2 => Fun.leakyReLU
      case 3 => Fun.identity

  private def weightInitF(_layerIndex: Int): Double =
    1.0 - 2.0 * rnd.nextDouble()

  private val initNeuralNetwork = Net(layers, activationF, weightInitF)

  private val inputValues = List.fill(firstLayerSize)(rnd.nextDouble())

  private val expectedOutput = List.fill(lastLayerSize)(rnd.nextDouble())

  private def train(inParallel: Boolean): Net =
    (1 to 3).foldLeft(initNeuralNetwork) { (net, _) =>
      if inParallel then net.parFit(0.1, inputValues, expectedOutput)
      else net.fit(0.1, inputValues, expectedOutput)
    }

  @Ignore
  @Test def `serial and parallel agree on a heavy network`(): Unit =
    val serialStartMillis = System.currentTimeMillis()
    val serialNet = train(inParallel = false)
    val serialPrediction = serialNet.predict(inputValues)
    val serialEndMillis = System.currentTimeMillis()

    val parallelStartMillis = System.currentTimeMillis()
    val parallelNet = train(inParallel = true)
    val parallelPrediction = parallelNet.predict(inputValues)
    val parallelEndMillis = System.currentTimeMillis()

    println(s"SERIAL: ${serialEndMillis - serialStartMillis} ms")
    println(s"PARALLEL: ${parallelEndMillis - parallelStartMillis} ms")

    assertEquals(lastLayerSize, serialPrediction.size)
    assertEquals(serialPrediction, parallelPrediction)
    assertEquals(serialNet, parallelNet)
