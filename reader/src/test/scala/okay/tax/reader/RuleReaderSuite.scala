package okay.tax.reader

import okay.llm.read.Read
import okay.scala3.*
import okay.tax.Rules

/** the reading with a fake model: each line's score set by the test; the lines asked in the rules' order */
class RuleReaderSuite extends munit.FunSuite:
  private def fake[A](p: A ! Read, score: String => Double): (A, Vector[String]) =
    var texts = Map.empty[Int, String]
    var asked = Vector.empty[String]
    def ids(s: String): Array[Int] = { val k = texts.size + 1000; texts += k -> s; Array(k) }
    val out = Read.run(p, new okay.llm.read.Reading:
      def answer[X](op: Read[X]): X = op match
        case Read.Prompt(system, user) =>
          assertEquals(system, Rules.Reading.system); ids(user).asInstanceOf[X]
        case Read.Encode(s) => ids(s).asInstanceOf[X]
        case Read.Score(_, options) =>
          val lines = options.map(o => texts.getOrElse(o.head, ""))
          asked = lines
          lines.map(score).asInstanceOf[X]
        case _ => sys.error(s"not faked: $op"))
    (out, asked)

  test("the rule with the best score is read; the lines are the rules' own, in their order"):
    val (r, asked) = fake(RuleReader.read[Read]("Ile wynosi podatek?"),
      l => if l == Rules.Reading.line("linear") then 3.0 else if l == Rules.Reading.line("scale") then 2.5 else 0.0)
    assertEquals(asked, Rules.all.map(r => Rules.Reading.line(r.id)))
    assertEquals(r.rule, "linear")
    assertEquals(r.second, Some("scale"))
    assertEqualsDouble(r.margin, 0.5, 1e-9)

  test("a tie goes to the first rule listed"):
    val (r, _) = fake(RuleReader.read[Read]("?"), _ => 1.0)
    assertEquals(r.rule, Rules.all.head.id)
