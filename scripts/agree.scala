//> using scala 3.3.8
//> using repository https://okay-effects.github.io/okay-tax/maven
//> using dep io.github.okay-effects::okay-tax-core:0.1.0
// THE PAGE'S ANSWER MEASURED (specs/tax.md §8): the taught reader's choices (okay-teach `measure`'s margins file,
// one line a held-out question in data/heldout.tsv's order) beside Rules.find's first: one rule shown when they
// agree, both when they do not. Usage: scala-cli scripts/agree.scala -- <margins.taught-plain.tsv>
import okay.tax.Rules
import java.nio.file.{Files, Path}
import scala.jdk.CollectionConverters.*

@main def agree(margins: String): Unit =
  val held = Files.readAllLines(Path.of("data/heldout.tsv")).asScala.toVector
    .filterNot(l => l.startsWith("#") || l.isBlank).map(_.split('\t'))
  val read = Files.readAllLines(Path.of(margins)).asScala.toVector.map(_.split('\t'))
  require(held.size == read.size, s"${held.size} questions, ${read.size} readings")
  val rows = held.zip(read).map((h, r) => (h(0), r(4), Rules.find(h(2), 1).headOption.fold("nothing")(_.id)))
  val (same, apart) = rows.partition((_, m, s) => m == s)
  val shownRight = rows.count((meant, m, s) => m == meant || s == meant)
  println(s"reader right ${rows.count((t, m, _) => m == t)}, search right ${rows.count((t, _, s) => s == t)} of ${rows.size}")
  println(s"agree on ${same.size}, right ${same.count((t, m, _) => m == t)}; apart on ${apart.size}: reader right " +
    s"${apart.count((t, m, _) => m == t)}, search right ${apart.count((t, _, s) => s == t)}, neither " +
    s"${apart.count((t, m, s) => m != t && s != t)}")
  println(s"the page shows the right rule (one or among two) for $shownRight of ${rows.size}")
