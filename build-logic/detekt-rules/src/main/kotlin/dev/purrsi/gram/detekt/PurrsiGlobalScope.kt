package dev.purrsi.gram.detekt

import io.gitlab.arturbosch.detekt.api.Config

/** Reports `GlobalScope` in production code (CLAUDE.md hard rule 6). */
class PurrsiGlobalScope(
    config: Config = Config.empty,
) : PurrsiBannedName(
        config,
        id = "PurrsiGlobalScope",
        banned = "GlobalScope",
        reason =
            "outlives every screen and account, and no test can wait for it: launch in a view model's scope, or " +
                "in the injected @ApplicationScope scope.",
        callsOnly = false,
    )
