package okay.tax.app

/** the words of the taught reader in the page (specs/tax.md §8), in the page's language */
final class ReaderWords(lang: String):
  private def t(en: String, pl: String, ru: String, uk: String): String = lang match
    case "en" => en
    case "ru" => ru
    case "uk" => uk
    case _ => pl

  val loadingModel = t("A small model reads your question in this page. The first time it is downloaded (about " +
    "320 MB), then it is read from this device. Nothing you write leaves the page.",
    "Twoje pytanie czyta mały model na tej stronie. Za pierwszym razem jest pobierany (ok. 320 MB), potem czytany z " +
      "urządzenia. Nic, co napiszesz, nie opuszcza strony.",
    "Ваш вопрос читает маленькая модель на этой странице. В первый раз она скачивается (около 320 МБ), потом " +
      "читается с устройства. Ничего из написанного не покидает страницу.",
    "Ваше питання читає маленька модель на цій сторінці. Уперше вона завантажується (близько 320 МБ), потім " +
      "читається з пристрою. Нічого з написаного не залишає сторінку.")
  def loadingStep(l: Loading): String =
    val (d, a) = (f"${l.done / 1048576}%.0f", f"${l.total / 1048576}%.0f")
    val pct = f"${l.fraction * 100}%.0f%% · "
    if l.file == Loading.prepare then t("Placing the model on this device's GPU…", "Umieszczam model w GPU " +
      "urządzenia…", "Размещаю модель в GPU устройства…", "Розміщую модель у GPU пристрою…")
    else pct + (if l.fromDevice then t(s"${l.file}: from this device — $d of $a MB",
      s"${l.file}: z tego urządzenia — $d z $a MB", s"${l.file}: с этого устройства — $d из $a МБ",
      s"${l.file}: з цього пристрою — $d з $a МБ")
    else t(s"${l.file}: downloading — $d of $a MB", s"${l.file}: pobieranie — $d z $a MB",
      s"${l.file}: загрузка — $d из $a МБ", s"${l.file}: завантаження — $d з $a МБ"))
  val readingNow = t("The model is reading your question…", "Model czyta twoje pytanie…",
    "Модель читает ваш вопрос…", "Модель читає ваше питання…")
  val agree = t("The model and the word search found the same rule.",
    "Model i wyszukiwanie po słowach wskazały ten sam przepis.",
    "Модель и поиск по словам нашли одно и то же правило.",
    "Модель і пошук за словами знайшли те саме правило.")
  val apart = t("The model and the word search found different rules. Both are below, the model's first; " +
    "check which one your question is about.",
    "Model i wyszukiwanie po słowach wskazały różne przepisy. Oba są niżej, najpierw wskazany przez model; " +
      "sprawdź, którego dotyczy twoje pytanie.",
    "Модель и поиск по словам нашли разные правила. Ниже оба, сначала найденное моделью; проверьте, о каком " +
      "из них ваш вопрос.",
    "Модель і пошук за словами знайшли різні правила. Нижче обидва, спершу знайдене моделлю; перевірте, якого " +
      "з них стосується ваше питання.")
  def modelFailed(why: String) = t(s"The model could not run here ($why); below is what the word search found.",
    s"Model nie mógł tu zadziałać ($why); niżej to, co znalazło wyszukiwanie po słowach.",
    s"Модель не смогла здесь работать ($why); ниже то, что нашёл поиск по словам.",
    s"Модель не змогла тут працювати ($why); нижче те, що знайшов пошук за словами.")
