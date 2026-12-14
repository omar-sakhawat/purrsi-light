package dev.purrsi.gram.push

/** The distributor apps, as Android reaches them ([AndroidDistributorChannel]): which are installed, and broadcasts. */
interface DistributorChannel {
    /** The installed distributor apps' package names, Purrsi's own left out. */
    fun installed(): List<String>

    /**
     * Sends [action] with the string [extras] to [distributor] only; a registration's broadcast identifies Purrsi
     * ([identify]) as the protocol asks.
     */
    fun send(
        distributor: String,
        action: String,
        extras: Map<String, String>,
        identify: Boolean,
    )
}
