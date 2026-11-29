The taught reader's adapter goes here as `reader.adapter.safetensors` (specs/tax.md §8): okay-teach's
`runs/<lesson>/competence/adapter/reader.adapter.safetensors`, the lesson on `tax-rules` released against `Rules.find`.
Not committed (like okay-invest's): copied in before `sbt publishSite`. Without it the page says the model could not
run and shows the word search's rules.

The one released is pinned by its sha256 in `adapter.sha256` (`none`: no reader published): `sbt publishSite`
refuses a missing adapter, another one, or one where none is pinned. Releasing a new one: copy it here, write its
`shasum -a 256` into `adapter.sha256`, raise `?v=` in `RuleReaderInPage.adapter`, commit, publish.
