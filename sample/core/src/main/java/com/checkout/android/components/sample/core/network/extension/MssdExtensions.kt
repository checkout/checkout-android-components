package com.checkout.android.components.sample.core.network.extension

/**
 * Derives the merchant-specific subdomain (MSSD) prefix from a client id.
 *
 * Takes the first 8 characters after the `cli_` prefix. This is a sample-app convenience so the MSSD
 * `baseUrlPrefix` can be set without manual entry; it is **not** a production contract. A real integration
 * uses the merchant-supplied prefix, and the backend may change this derivation at any time.
 *
 * @return the derived prefix, or an empty string when no `cli_` segment is present.
 */
fun String?.toMssdPrefix(): String = this?.substringAfter("cli_", "")?.take(8).orEmpty()

/**
 * Prepends the MSSD as a DNS label so create/submit payment-session calls hit the same `{prefix}.` host the
 * SDK routes to. The SDK config and the create/submit host must agree, otherwise the session is created on a
 * different host than the SDK routes to and the backend rejects the resulting token.
 *
 * A blank prefix leaves the URL unchanged.
 */
fun String.withMssdPrefix(prefix: String): String = prefix.takeIf { it.isNotBlank() }?.let { replaceFirst("https://", "https://$it.") } ?: this
