package okay.tax.reader

import okay.llm.read.Read
import okay.scala3.*
import okay.tax.Rules

/**
 * THE QUESTION READ INTO A RULE (specs/tax.md §8), a program over okay-llm's `Read`: the model told
 * `Rules.Reading.system`, the question as the user's words, each rule's line (`Rules.Reading.line`, then a newline)
 * weighed after them (`Read.score`), the best chosen. It is okay-teach's `Reader.read` for one hole, plain scoring,
 * word for word — the reader was taught with these lines, so the page reads with them. The margin (the best's score
 * over the runner-up's) is its doubt. The same program on the JVM and in the page (WebGPU, WebGL2).
 */
object RuleReader:
  /** what the reading gave: the rule chosen, its margin over the runner-up, the runner-up */
  final case class Reading(rule: String, margin: Double, second: Option[String])

  def read[R[_]](text: String)(using In[Read, R]): Reading ! R =
    val ids = Rules.all.map(_.id)
    for
      prompt <- Read.prompt[R](Rules.Reading.system, text)
      newline <- Read.encode[R]("\n").map(_.head)
      tokens <- Read.each[String, Array[Int], R](ids)(id => Read.encode[R](Rules.Reading.line(id)))
      scores <- Read.score[R](prompt, tokens.map(_ :+ newline))
    yield
      // the first of the best: the rules' order breaks a tie (okay-frames' `Reading.weighed`)
      val best = scores.indices.foldLeft(0)((b, i) => if scores(i) > scores(b) then i else b)
      val rest = scores.indices.filter(_ != best)
      val second = rest.maxByOption(scores(_))
      Reading(ids(best), second.fold(Double.PositiveInfinity)(s => scores(best) - scores(s)), second.map(ids(_)))
