package okay.tax.app

import okay.scala3.*
import okay.tax.reader.RuleReader

/** how far the model's loading is: the file being read, the bytes so far of all, from the device's cache or the
 * network */
final case class Loading(file: String, done: Double, total: Double, fromDevice: Boolean):
  def fraction: Double = if total <= 0 then 0 else math.min(1.0, done / total)

object Loading:
  /** the step after the files: the model placed on the device's GPU */
  val prepare = "prepare"

/**
 * THE TAUGHT READER, as the page asks it (specs/tax.md §8): a question read into a rule by the small model — the
 * released Qwen3-0.6B with okay-teach's adapter, in the browser. Its reading, or why it could not run here; and while
 * it loads, how far it is (`Progress`: the next step, `None` once it is ready or has failed — then `Read` says why).
 * Handler: the page's (`RuleReaderInPage`); `none` elsewhere.
 */
enum RuleModel[X]:
  case Read(question: String) extends RuleModel[Either[String, RuleReader.Reading]]
  case Progress() extends RuleModel[Option[Loading]]

object RuleModel:
  def read[R[_]](question: String)(using In[RuleModel, R]): Either[String, RuleReader.Reading] ! R =
    perform[RuleModel](Read(question))
  def progress[R[_]](using In[RuleModel, R]): Option[Loading] ! R = perform[RuleModel](Progress())

  /** no model here: every reading says so (tests, a face with no device) */
  def none[R[_], Rest[_], A](p: A ! R)(using Split[RuleModel, R, Rest]): A ! Rest =
    handle(p, Handler.tail[RuleModel, Rest, A, A](pure)([X] => (op: RuleModel[X]) => op match
      case Read(_) => Left("no model here")
      case Progress() => None))
