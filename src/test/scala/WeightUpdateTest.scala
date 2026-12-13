import org.junit.Test
import org.junit.Assert.*
import synapses.lib._

class WeightUpdateTest:

  private val learningRate = 0.5

  private val inputValues = List(0.3, -0.2)

  private val expectedOutput = List(0.7)

  private def loss(net: Net, xs: List[Double], ys: List[Double]): Double =
    net.predict(xs)
      .zip(ys)
      .map { case (prediction, value) =>
        0.5 * (prediction - value) * (prediction - value)
      }
      .sum

  private def withWeight(net: Net,
                         layerIndex: Int,
                         neuronIndex: Int,
                         weightIndex: Int,
                         newWeight: Double): Net =
    Net(
      net.layers.zipWithIndex.map { case (layer, li) =>
        if li != layerIndex then layer
        else
          layer.zipWithIndex.map { case (neuron, ni) =>
            if ni != neuronIndex then neuron
            else
              neuron.copy(
                weights = neuron.weights.zipWithIndex.map { case (w, wi) =>
                  if wi == weightIndex then newWeight else w
                }.to(LazyList)
              )
          }
      }
    )

  @Test def `fit updates every weight by its gradient`(): Unit =
    val net = Net(List(2, 2, 1), 42L)
    val fitted = net.fit(learningRate, inputValues, expectedOutput)
    val h = 1e-6

    net.layers.zipWithIndex.foreach { case (layer, layerIndex) =>
      layer.zipWithIndex.foreach { case (neuron, neuronIndex) =>
        neuron.weights.zipWithIndex.foreach { case (weight, weightIndex) =>
          val numericGradient =
            (loss(withWeight(net, layerIndex, neuronIndex, weightIndex, weight + h), inputValues, expectedOutput) -
              loss(withWeight(net, layerIndex, neuronIndex, weightIndex, weight - h), inputValues, expectedOutput)) / (2.0 * h)
          val expected = weight - learningRate * numericGradient
          val actual = fitted.layers(layerIndex)(neuronIndex).weights(weightIndex)
          assertEquals(
            s"layer $layerIndex, neuron $neuronIndex, weight $weightIndex",
            expected,
            actual,
            1e-5
          )
        }
      }
    }
