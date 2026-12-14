package dev.purrsi.gram.detekt

import io.gitlab.arturbosch.detekt.api.Config

/**
 * Reports `runBlocking` in production code (`.claude/rules/kotlin.md`): it holds its thread until its coroutine ends.
 * Where a caller must have the result before it returns, the call is suppressed with the reason.
 */
class PurrsiRunBlocking(
    config: Config = Config.empty,
) : PurrsiBannedName(
        config,
        id = "PurrsiRunBlocking",
        banned = "runBlocking",
        reason =
            "holds its thread until the coroutine ends: suspend instead. Where a caller must have the result " +
                "before it returns, suppress it with the reason.",
        callsOnly = true,
    )
