package dev.purrsi.gram.feature.miniapp

import dev.purrsi.gram.core.navigation.MiniAppRoute
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** The source names other modules put in a [MiniAppRoute] are this module's [MiniAppSource]s. */
class MiniAppSourceTest {
    @Test
    fun `the route's source names are the sources'`() {
        val names =
            listOf(
                MiniAppRoute.SOURCE_BUTTON,
                MiniAppRoute.SOURCE_KEYBOARD,
                MiniAppRoute.SOURCE_MAIN,
                MiniAppRoute.SOURCE_LINK,
            )

        assertEquals(MiniAppSource.entries.map { it.name }, names)
    }
}
