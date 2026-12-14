package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toCountry
import dev.purrsi.gram.core.data.mapper.toPhoneNumberInfo
import dev.purrsi.gram.core.domain.model.Country
import dev.purrsi.gram.core.domain.model.PhoneNumberInfo
import dev.purrsi.gram.core.domain.repository.CountryRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import org.drinkless.tdlib.TdApi

/** [CountryRepository] on TDLib's country list, which works before login too. */
@AccountScoped
class TdlibCountryRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : CountryRepository {
        override suspend fun countries(): Outcome<List<Country>> =
            client.request(TdApi.GetCountries()).map { result -> result.countries.orEmpty().map { it.toCountry() } }

        override suspend fun currentCountryCode(): Outcome<String> =
            client.request(TdApi.GetCountryCode()).map { it.text.orEmpty() }

        override suspend fun phoneNumberInfo(phoneNumberPrefix: String): Outcome<PhoneNumberInfo> =
            client.request(TdApi.GetPhoneNumberInfo(phoneNumberPrefix)).map { it.toPhoneNumberInfo() }
    }
