import com.github.tototoshi.csv._
import java.io.File
import org.junit.{Ignore, Test}
import org.junit.Assert.*
import scala.io.Source
import synapses.lib._

class ScoreExperiment:

  private val trainSize = 5000

  private val testSize = 1000

  private val epochs = 5

  private val learningRate = 0.1

  private val minimumAccuracy = 0.85

  @Ignore
  @Test def `mnist accuracy`(): Unit =
    val preprocessorSource = Source.fromFile("test-resources/preprocessor.json")
    val preprocessorJson = preprocessorSource.getLines().mkString
    preprocessorSource.close()

    val codec = Codec(preprocessorJson)

    def encode(header: Seq[String], row: Seq[String]): (List[Double], List[Double]) =
      codec.encode(header.zip(row).toMap).splitAt(10)

    val trainReader = CSVReader.open(new File("test-resources/mnist.csv"))
    val trainIterator = trainReader.iterator
    val header = trainIterator.next()
    val trainData =
      trainIterator.take(trainSize).map(row => encode(header, row)).toVector

    val testReader = CSVReader.open(new File("test-resources/mnist.csv"))
    val testData =
      testReader.iterator.drop(1 + trainSize).take(testSize)
        .map(row => encode(header, row)).toVector

    val startMillis = System.currentTimeMillis()

    val trainedNet = (1 to epochs).foldLeft(Net(List(784, 64, 10), 1000L)) {
      (net, _) =>
        trainData.foldLeft(net) { case (current, (ys, xs)) =>
          current.fit(learningRate, xs, ys)
        }
    }

    val accuracy =
      Stats.score(testData.map { case (ys, xs) =>
        (ys, trainedNet.predict(xs))
      }.iterator)

    val endMillis = System.currentTimeMillis()

    println(s"MNIST accuracy: $accuracy (${endMillis - startMillis} ms)")
    assertTrue(
      s"expected accuracy > $minimumAccuracy, but was $accuracy",
      accuracy > minimumAccuracy
    )

    trainReader.close()
    testReader.close()
