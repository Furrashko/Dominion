package dominion.util

import java.io.{ByteArrayOutputStream, PrintStream, StringReader}

import scala.Console

/** Test helpers for code that reads from stdin and writes to stdout directly. */
object TestConsole {

  def withInput[A](input: String)(body: => A): A =
    Console.withIn(new StringReader(input))(body)

  def capture[A](body: => A): (A, String) = {
    val buffer = new ByteArrayOutputStream
    val stream = new PrintStream(buffer, true, "UTF-8")
    val result = Console.withOut(stream)(body)
    (result, buffer.toString("UTF-8"))
  }
}
