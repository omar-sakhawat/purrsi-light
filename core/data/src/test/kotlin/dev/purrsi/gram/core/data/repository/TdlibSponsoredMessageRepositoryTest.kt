package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.ReportOption
import dev.purrsi.gram.core.domain.model.ReportOptionId
import dev.purrsi.gram.core.domain.model.SponsoredMessages
import dev.purrsi.gram.core.domain.model.SponsoredReportResult
import dev.purrsi.gram.core.tdlib.TdError
import dev.purrsi.gram.core.tdlib.TdResult
import dev.purrsi.gram.core.testing.FakeTdlibClient
import dev.purrsi.gram.core.testing.SponsoredFixtures
import dev.purrsi.gram.core.testing.TdApiFixtures
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.drinkless.tdlib.TdApi
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * The owner's 2026-12-23 decision removed advertising from the messenger: [TdlibSponsoredMessageRepository]
 * never asks TDLib for sponsored messages and always answers none, whatever TDLib would have said. Opening
 * one and reporting one still send their requests for the interface's sake.
 */
class TdlibSponsoredMessageRepositoryTest {
    private val client = FakeTdlibClient()
    private val repository = TdlibSponsoredMessageRepository(client)

    @Test
    fun `never asks TDLib and always answers none`() =
        runTest {
            val acme = SponsoredFixtures.sponsoredMessage(id = 10, title = "Acme")
            val answer = SponsoredFixtures.sponsoredMessages(acme, messagesBetween = 5)
            client.on(TdApi.GetChatSponsoredMessages::class, TdResult.Success(answer))

            assertEquals(Outcome.Success(SponsoredMessages.None), repository.sponsoredMessages(CHAT))
            assertEquals(emptyList<TdApi.GetChatSponsoredMessages>(), client.sentOf<TdApi.GetChatSponsoredMessages>())
        }

    @Test
    fun `no sponsored messages is none`() =
        runTest {
            client.on(TdApi.GetChatSponsoredMessages::class, TdResult.Success(SponsoredFixtures.sponsoredMessages()))

            assertEquals(Outcome.Success(SponsoredMessages.None), repository.sponsoredMessages(CHAT))
        }

    @Test
    fun `a flood wait cannot surface because nothing is asked`() =
        runTest {
            val floodWait = TdApiFixtures.floodWait(seconds = 12)
            client.on(
                TdApi.GetChatSponsoredMessages::class,
                TdResult.Failure(TdError(floodWait.code, floodWait.message)),
            )

            assertEquals(Outcome.Success(SponsoredMessages.None), repository.sponsoredMessages(CHAT))
            assertEquals(emptyList<TdApi.GetChatSponsoredMessages>(), client.sentOf<TdApi.GetChatSponsoredMessages>())
        }

    @Test
    fun `a click sends the message and whether its media was clicked`() =
        runTest {
            client.on(TdApi.ClickChatSponsoredMessage::class, TdResult.Success(TdApi.Ok()))

            val result = repository.click(CHAT, MESSAGE, isMediaClick = true)

            val request = client.sentOf<TdApi.ClickChatSponsoredMessage>().single()
            assertEquals(Outcome.Success(Unit), result)
            assertEquals(listOf(CHAT, MESSAGE), listOf(request.chatId, request.messageId))
            assertEquals(listOf(true, false), listOf(request.isMediaClick, request.fromFullscreen))
        }

    @Test
    fun `the first report sends an empty option, a chosen option its id`() =
        runTest {
            client.on(TdApi.ReportChatSponsoredMessage::class, TdResult.Success(TdApi.ReportSponsoredResultOk()))

            repository.report(CHAT, MESSAGE)
            repository.report(CHAT, MESSAGE, ReportOptionId(byteArrayOf(7, 8)))

            val requests = client.sentOf<TdApi.ReportChatSponsoredMessage>()
            assertEquals(listOf(CHAT, CHAT), requests.map { it.chatId })
            assertEquals(listOf(MESSAGE, MESSAGE), requests.map { it.messageId })
            assertArrayEquals(ByteArray(0), requests[0].optionId)
            assertArrayEquals(byteArrayOf(7, 8), requests[1].optionId)
        }

    @Test
    fun `each report result maps`() =
        runTest {
            val options =
                arrayOf(
                    SponsoredFixtures.reportOption(byteArrayOf(1), "Spam"),
                    SponsoredFixtures.reportOption(byteArrayOf(2), "Scam"),
                )
            val answers =
                listOf(
                    TdApi.ReportSponsoredResultOk() to SponsoredReportResult.Reported,
                    TdApi.ReportSponsoredResultAdsHidden() to SponsoredReportResult.AdsHidden,
                    TdApi.ReportSponsoredResultPremiumRequired() to SponsoredReportResult.PremiumRequired,
                    TdApi.ReportSponsoredResultFailed() to SponsoredReportResult.Failed,
                    TdApi.ReportSponsoredResultOptionRequired("Why?", options) to
                        SponsoredReportResult.OptionRequired(
                            "Why?",
                            persistentListOf(
                                ReportOption(ReportOptionId(byteArrayOf(1)), "Spam"),
                                ReportOption(ReportOptionId(byteArrayOf(2)), "Scam"),
                            ),
                        ),
                )

            for ((answer, expected) in answers) {
                client.on(TdApi.ReportChatSponsoredMessage::class, TdResult.Success(answer))

                assertEquals(Outcome.Success(expected), repository.report(CHAT, MESSAGE))
            }
        }

    private companion object {
        const val CHAT = -1_000_000_000_200L
        const val MESSAGE = 1L shl 30
    }
}
