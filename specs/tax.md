# okay-tax — take-home pay and taxes in Poland, from the statutes

A calculator, not tax advice (doradztwo podatkowe is a regulated profession in Poland). Every number it uses is a
value stated in a statute or an official notice, kept with the statute's own words.

## 1. The theory of a year as data

`PayTheory.y2026`: each value (`Stated(value, source, quote)`) — the PIT scale (12% / 32%, threshold 120 000,
reducing amount 3600), the employee's costs (250 a month), the linear tax (19%), ryczałt rates, ZUS bases and
contributions (full, preferential, ulga na start), the health contribution (9%, 4.9% linear with its deduction
limit, the three ryczałt tiers, the minimum), the annual cap on pension and disability contributions.

The texts are in `sources/2026/` (from the Sejm ELI API, the ZUS notice, M.P. 2025 poz. 1274). `QuotesSuite` checks
that every quote is in its source, word for word: a value with no quote in a statute is not used.

## 2. The calculations

- `Pay.employment(t, gross)`: an employment contract (UoP), month by month: the cap on contributions, the threshold
  crossed in the year, the reducing amount 300 a month.
- `Jdg.year(t, revenue, costs, form, zus, sickness)`: a sole trader (JDG) on the scale, the linear tax or ryczałt,
  with full, preferential or no social contributions (ulga na start), voluntary sickness insurance or not.
- `Jdg.compare`: the forms side by side.

The laws (`PaySuite`): the ZUS tables, the health tiers, the minimum wage's net (3605.85), each form's worked
examples, and the pay laws over drawn inputs (more gross never less take-home; parts add up to the gross).

## 3. The page

okay-ui screens in the browser (Scala.js), in Polish (the default), English, Russian and Ukrainian. The form takes a
UoP gross and/or a B2B revenue (or a day rate and days), a ryczałt rate, costs, sickness insurance. The result is
every option sorted by the year's take-home, the first month of the best four part by part, and where every number
comes from (the statute's words).

## 4. The year's return

`Annual` (`core/.../Annual.scala`): an employer's year as its PIT-11 says it (`Pit11`), a JDG's as its books do
(`Books`); the returns of the year (`Annual.year`):

- PIT-37 (employment) or PIT-36 (with a JDG on the scale): the base is the income less each person's social
  contributions (art. 26 ust. 1 pkt 2); jointly with a spouse (art. 6 ust. 2) or as a single parent with a child
  (art. 6 ust. 4c) twice the tax of half; the children's relief (art. 27f: 92.67 a month the first two, 166.67 the
  third, 225 each next; one child within 112 000 married or single parent, 56 000 otherwise), the part the tax
  cannot take paid back up to the contributions (ust. 8–10).
- PIT-36L: 19% of the income less the social contributions and the health ones up to 14 100.
- PIT-28: the rate of the revenue less the social contributions and half the health ones.
- Bases and taxes rounded to full złoty (Ordynacja podatkowa art. 63 § 1, `sources/2026/op-2026.txt`).

The laws (`AnnualSuite`): the scale's own figures, the relief's amounts and limits, worked returns; the advances
the engine withholds come to the return within 12 zł (UoP and every JDG form and ZUS); filing jointly never costs
more than apart; the relief never raises the tax. Not yet: losses carried over, other reliefs (internet, donations,
IKZE), several ryczałt rates in one year, a child for part of the year.

The page: the return's own screen, and from the calculator's result the return at that pay (its PIT-11 filled in).

## 5. The questions about the rules

`Rules` (`core/.../Rules.scala`): 24 rules of the statutes as data — how people ask about each (phrases in Polish,
English, Russian, Ukrainian; the first its title), what it says in each language, and where it stands (`Cite`: the
source, the article, the words verbatim). The scale and the reducing amount, the employee's costs, filing jointly
and as a single parent and when neither is open (art. 6 ust. 8), the children's relief and its paid-back part, the
linear tax (19%, choosing it, its health contribution), ryczałt (rates, the 2 000 000 euro limit, its health
contribution), the health contribution on the scale, ZUS 2026, the exemptions of art. 21 ust. 1 pkt 148 and 152–154
and their shared cap, the internet, donations, thermal modernisation, the deadline, rounding.

`Rules.find(question)`: the question's words to stems (diacritics off, the first five letters, the words of asking
itself left out), each weighed by how few rules have it, twice in a rule's asks as in what it says.

The laws: every quote in its source (`QuotesSuite`, a line end's hyphen joined), every rule in four languages, each
way a rule is asked finds it first, questions in people's own words find the right rule (`RulesSuite`).

The page: "Pytania o przepisy" — a question or a rule from the list; each rule said and quoted. The year's return
says, with the rule, why a spouse files apart (`Return.notes`).

## 6. Next

1. A reader that understands the question (okay-desk's frames: the rules are the choices) beside the words' search,
   measured against it on held-out questions.
2. More of the year: losses carried over, IKZE, a child for part of the year, several ryczałt rates.

### 6.1 The measure (2026-11-26)

`data/heldout.tsv`: 192 questions (24 rules × 4 languages × 2) written before any measure, never used to tune the asks
or a reader. The word search (`HeldoutSuite`, its floor): the right rule first 134 (pl 29, en 29, ru 39, uk 37 of
48), among the first three 171. It misses what names no rule's words ("światłowód", "1234,49 zł", "I am 24 and
employed") and parts joint filing from the rule that closes it.

### 6.2 A model choosing the rule (2026-11-26, okay-desk `RuleLines`, `DomainBench data/heldout.tsv`)

The rule as one line `rule: <English title>`, the options weighed by the model (okay-desk's frames), right first of
192: Qwen3-0.6B 16 (it takes the first rules listed: `scale` 114 times, `free` 63), with what each says 20; the
0.6B with the self-play adapter sp3 51; 1.7B 46; 4B 89, with what each says 80. Among the word search's first three
only (in the rules' own order): 4B 133, with what each says 128, sp3 92. No model beats the search (134).

Together (`okay-desk-private/rules/agree.scala`): the search and the 4B among three agree on 124, right 107 (86%,
the search alone 70%); apart on 68, the search right 27, the model 26, neither 15. A model is a second opinion here,
not a reader, and the one that gives it (4B) does not fit a phone's page. The page keeps the search and shows its
first three (171 of 192 among them). Next if wanted: train the small model on this domain from a teacher's
questions (never the held-out ones), then measure again.

## 7. More of the year (2026-11-26)

- A past loss of the business (art. 9 ust. 3, `PastLoss`, `Annual.lossAllowed`): from the income of the same
  business only (the scale or the linear tax; ryczałt has none), a loss up to 5 000 000 not yet touched at once,
  else at most half of it a year. Losses older than five years are the caller's to leave out.
- The deductions from the income (`Deductions`, `Annual.deducted`): the internet up to 760, thermal modernisation up
  to 53 000 (on the linear return too: art. 26h names art. 30c ust. 2), donations up to 6% of the income less the
  contributions; none below zero. In `Annual.year` the loss and thermal modernisation go with a linear business's
  return, the internet and donations with the scale's.
- The children's relief month by month (`childMonths`): a month's amount by the number of children in it; the
  one-child limit only when there never was more than one child (art. 27f ust. 2b).
- The rule `loss` among the questions. It took two held-out questions by common words ("five", "deduct", "income"):
  the floor is now 133 first, 169 among three, kept rather than tuned on those questions.

Not yet: several ryczałt rates in one year (how the deductions split between rates is not settled here), IKZE (its
limit is announced, not in the statute), losses on ryczałt's past years under the scale.

## 8. The taught reader in the page (plan, 2026-11-28)

The rule Q&A gets a reader that understands the question. It was taught by okay-teach (Qwen3-0.6B + LoRA, phone-sized,
WebGPU in the page). The word search stays beside it.

1. **One wording of the reader** (`Rules.Reading`: its system prompt, a rule as the line `rule: <English title>`)
   in this core. okay-teach's `TaxRules` domain uses it, so what was trained and what the page reads are the same
   words. okay-tax-core 0.1.0 is republished.
2. **The reader taught against THIS search**: okay-teach's gate compares with the domain's strongest no-model reader.
   Here that is `Rules.find` (134 of the 192 held-out first), not okay-teach's generic word search (115). Released
   only if it beats `find` by more than chance.
3. **The page** (`RulesApp`): a question → the reader's rule and `find`'s first. Agreeing, one answer; apart, both,
   each with its quote. The model loads on the first question; the adapter is in `reader/`; the base model is
   okay-desk's parts, like okay-invest.
4. Measured on `data/heldout.tsv` before anything is published: right first, agreeing, apart. The page is published
   only after the owner's OK.

### 8.1 Built (2026-11-28)

- `reader/` (JVM + Scala.js): `RuleReader.read` over okay-llm's `Read`. It reads with `Rules.Reading.system` and
  each rule's `Rules.Reading.line` plus a newline, weighed by `Read.score` after the prompt. The best is taken, a tie
  going to the first rule, and the margin is taken over the runner-up. This is okay-teach's `Reader.read` for one hole
  with plain scoring. `RuleReaderSuite` uses a fake model.
- `app/`: the effect `RuleModel` (`Read(question)`, `Progress()`, a `none` handler) and its page handler
  `RuleReaderInPage` (okay-invest's `ReaderInPage`). The base model is okay-desk's `model-full` parts in the cache
  `okay-desk-model`; the adapter is `reader/reader.adapter.safetensors?v=1` in the cache `okay-tax-reader`. The
  device is WebGPU, else WebGL2; on the CPU the page says no. The adapter is fetched first, so a page without one
  fails at once. `InTheBrowser` wraps the program in the handler, and `App` and `RulesApp` carry `RuleModel`.
- `RulesApp.asked`: the question goes to the model. The first time, the loading is shown step by step
  (`ReaderWords`, four languages). Then:
  - **agreeing** with `Rules.find`'s first: that rule, with "the model and the word search found the same rule";
  - **apart**: the model's rule, then the search's first, with "found different rules — check which";
  - **the model cannot run**: the search's rules as before, with why.

  A rule chosen from the list is shown as before.
- `app/web/reader/README.md`: which file goes there. The `.safetensors` is not committed (`.gitignore`), as
  okay-invest does.

Checked locally (Chrome via Playwright, `sbt web` served from `app/target/web`): with no adapter, a question gives
the note and the search's rules (the note "HTTP 404" names the missing file). Not yet checked: the model's own path,
which needs the adapter from okay-teach's lesson, then the held-out measure in the page.

### 8.2 The reader released for the page (2026-11-28)

Taught by okay-teach (`okay-teach drive tax-rules data/heldout.tsv model runs/p1-tax`). The 35B wrote the questions
and drove the lesson, and the gate compared with `Rules.find`. The released vote of three adapters is 151 of 192 (in
two 174), against the search's 133. The page needs one adapter, so it takes the first lesson round's
`adapter-387`, 387 questions: alone it is right on **145** of 192 (pl 32, en 37, ru 39, uk 37 of 48), in two 169.
The 1187-question adapters alone gave 124–132. sha256
`f1c50975569095760577050c659876d3563e83a13c7231e6d99d9ebc09fb37a7`, pinned in `app/web/reader/adapter.sha256`.

What the page then shows, measured on the 192 (`scala-cli scripts/agree.scala -- <the measure's margins file>`):

| | questions | right |
|---|---|---|
| the reader and `find` agree → one rule | 121 | 109 (90%) |
| they differ → both rules | 71 | 60 among the two (reader 36, search 24, neither 11) |
| **the page shows the right rule** | 192 | **169 (88%)**, with one or two rules |

The page before this showed the search's first three, which held the right rule 171 times. Now it shows one or two
rules, and when it shows one, that rule is right 9 times in 10.

Published 2026-11-29 with the owner's OK (`sbt publishSite`); the live adapter's sha256 checked against the pin.
