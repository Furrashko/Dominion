package dominion.util

/** Boundary for terminal input/output used by the TUI adapters and views. */
trait ConsoleIO:
  def readLine(): String
  def print(message: String): Unit
  def println(message: String): Unit

object ConsoleIO:
  /** Production adapter around the process console. */
  val system: ConsoleIO = new ConsoleIO:
    override def readLine(): String = scala.io.StdIn.readLine()
    override def print(message: String): Unit = Predef.print(message)
    override def println(message: String): Unit = Predef.println(message)
