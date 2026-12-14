package dev.purrsi.gram.detekt

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

/** The `purrsi` detekt rule set; its defaults live in `config/config.yml` of this jar. */
class PurrsiRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = "purrsi"

    override fun instance(config: Config): RuleSet =
        RuleSet(
            ruleSetId,
            listOf(
                PurrsiHardcodedToken(config),
                PurrsiMotionDefault(config),
                PurrsiGlobalScope(config),
                PurrsiRunBlocking(config),
                PurrsiComposedModifier(config),
                PurrsiSubcomposeAsyncImage(config),
                PurrsiPlatformLinks(config),
            ),
        )
}
