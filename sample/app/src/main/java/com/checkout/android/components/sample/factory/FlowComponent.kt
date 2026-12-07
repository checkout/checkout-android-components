package com.checkout.android.components.sample.factory

import android.content.Context
import com.checkout.android.components.sample.core.BuildConfig
import com.checkout.android.components.sample.core.model.Address
import com.checkout.android.components.sample.core.model.AddressAndPhoneNumber
import com.checkout.android.components.sample.core.model.Customer
import com.checkout.android.components.sample.core.model.Phone
import com.checkout.android.components.sample.core.network.extension.toMssdPrefix
import com.checkout.android.components.sample.core.network.model.session.PaymentMethodConfiguration
import com.checkout.android.components.sample.core.network.model.session.PaymentSessions
import com.checkout.android.components.sample.core.network.model.session.StoredCardConfiguration
import com.checkout.android.components.sample.core.network.model.session.SubmitPaymentSession
import com.checkout.android.components.sample.core.network.repository.PaymentSessionRepository
import com.checkout.android.components.sample.extension.toDesignTokens
import com.checkout.android.components.sample.extension.toPaymentSessionLocale
import com.checkout.android.components.sample.ui.model.Components
import com.checkout.android.components.sample.ui.model.PaymentMethods
import com.checkout.android.components.sample.ui.model.Settings
import com.checkout.android.components.sample.ui.model.StoredCardSettings
import com.checkout.components.core.CheckoutComponentsFactory
import com.checkout.components.interfaces.Environment
import com.checkout.components.interfaces.api.CheckoutComponents
import com.checkout.components.interfaces.api.PaymentMethodComponent
import com.checkout.components.interfaces.component.CheckoutComponentConfiguration
import com.checkout.components.interfaces.component.ComponentCallback
import com.checkout.components.interfaces.component.ComponentOption
import com.checkout.components.interfaces.model.ApiCallResult
import com.checkout.components.interfaces.model.ComponentName
import com.checkout.components.interfaces.model.PaymentMethodName
import com.checkout.components.interfaces.model.PaymentSessionResponse
import com.checkout.components.interfaces.model.contact.Country
import com.checkout.components.interfaces.model.paymentsession.PaymentSessionSubmissionResult
import com.checkout.components.paymentmethods.redirect.tabby.Tabby
import com.checkout.components.paymentmethods.redirect.tamara.Tamara
import com.checkout.components.wallet.wrapper.GooglePayFlowCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * A factory and helper class responsible for managing the initialization of checkout components.
 *
 * This class facilitates the creation of [CheckoutComponentConfiguration] by interacting with the [PaymentSessionRepository],
 * manages the instantiation of [CheckoutComponents], and provides specific payment method components like Flow and Card.
 * It also handles the integration of flow coordinators, such as Google Pay, and ensures activity results are
 * correctly propagated to the active checkout session.
 *
 * @property repository The repository used to create and manage payment sessions.
 */
class FlowComponent @Inject constructor(
  private val repository: PaymentSessionRepository,
) {

  private var checkoutComponent: CheckoutComponents? = null
  private var paymentSessionId: String? = null

  /**
   * Builds a [CheckoutComponentConfiguration] used to initialize checkout components for all payments relevant components.
   *
   * @param context The application context.
   * @param settings The user-defined settings for the checkout components.
   * @param storedCardSettings The stored card settings that drive both the session's `stored_card`
   * payment method configuration and the component's stored card configuration.
   * @param callbacks The component callbacks to be used for handling component events.
   *
   * @return A [CheckoutComponentConfiguration] initialized with the provided settings and session data.
   */
  suspend fun createConfigurationFromSettings(
    context: Context,
    settings: Settings = Settings(),
    storedCardSettings: StoredCardSettings = StoredCardSettings(),
    callbacks: ComponentCallback,
  ): CheckoutComponentConfiguration {
    val publicKey = when (settings.environment) {
      Environment.SANDBOX -> BuildConfig.SANDBOX_PUBLIC_KEY
      Environment.PRODUCTION -> BuildConfig.PRODUCTION_PUBLIC_KEY
    }

    val processingChannelId = when (settings.environment) {
      Environment.SANDBOX -> BuildConfig.SANDBOX_PROCESSING_CHANNEL_ID
      Environment.PRODUCTION -> BuildConfig.PRODUCTION_PROCESSING_CHANNEL_ID.ifEmpty { null }
    }

    val baseUrlPrefix = resolveBaseUrlPrefix(settings.environment)

    val paymentSession = PaymentSessions(
      enabledPaymentMethods = enablePaymentMethod(settings, storedCardSettings),
      processingChannelId = processingChannelId,
      locale = settings.psLocale.toPaymentSessionLocale(),
      currency = settings.psCurrency,
      billing = buildAddressAndPhone(settings.psCountry),
      customer = buildCustomer(settings.psCountry, settings.psEmail, settings.psPhoneNumber),
      shipping = buildAddressAndPhone(settings.psCountry),
      paymentMethodConfiguration = buildPaymentMethodConfiguration(storedCardSettings),
    )

    val response = repository.createPaymentSession(
      environment = settings.environment,
      paymentSessions = paymentSession,
      baseUrlPrefix = baseUrlPrefix,
    ).also { paymentSessionId = it.id }

    val flowCoordinator = createGooglePlayFlowCoordinator(context, settings)?.let {
      mapOf(PaymentMethodName.GooglePay to it)
    } ?: mapOf()

    return CheckoutComponentConfiguration(
      context = context,
      publicKey = publicKey,
      environment = settings.environment,
      paymentSession = PaymentSessionResponse(
        response.id,
        response.secret,
      ),
      baseUrlPrefix = baseUrlPrefix,
      flowCoordinators = flowCoordinator,
      locale = settings.locale,
      appearance = settings.appearance.toDesignTokens(),
      componentCallback = callbacks,
    )
  }

  /**
   * Asynchronously creates an instance of [CheckoutComponents] using the provided configuration.
   *
   * This function runs on the IO dispatcher to offload the heavy initialization work from the main thread.
   * It creates a new [CheckoutComponents] instance via the [CheckoutComponentsFactory] and maintains
   * a reference to it for later activity result handling.
   *
   * @param configuration The configuration settings used to initialize the checkout components.
   *                      This should contain all necessary parameters like public key, environment,
   *                      payment session, and payment method coordinators.
   * @return An initialized [CheckoutComponents] instance ready to create specific payment method components.
   *
   * @throws Exception If the factory fails to create the components instance (propagated from factory)
   *
   * @see CheckoutComponentConfiguration
   * @see CheckoutComponentsFactory
   */
  suspend fun createComponents(
    configuration: CheckoutComponentConfiguration,
  ): CheckoutComponents = withContext(context = Dispatchers.IO) {
    CheckoutComponentsFactory(configuration).create().also { checkoutComponent = it }
  }

  /**
   * Creates a [PaymentMethodComponent] specifically for the Flow component.
   *
   * @param checkoutComponents The [CheckoutComponents] instance used to initialize the component.
   *                          This should be a previously created instance from [createComponents].
   * @param specificOptions Optional component-specific configuration options. If not provided,
   *                       default options will be used. Can be used to customize Flow behavior,
   *                       appearance, or other component-specific settings.
   * @return A [PaymentMethodComponent] configured for [ComponentName.Flow] that can be used
   *         to display payment method options to the user.
   *
   * @see CheckoutComponents.create
   * @see ComponentName.Flow
   * @see ComponentOption
   *
   * @return A [PaymentMethodComponent] configured for [ComponentName.Flow].
   */
  fun createFlowPaymentMethodComponent(
    checkoutComponents: CheckoutComponents,
    specificOptions: ComponentOption? = null,
  ): PaymentMethodComponent = checkoutComponents.create(
    componentName = ComponentName.Flow,
    specificOptions = specificOptions,
  )

  /**
   * Creates a [PaymentMethodComponent] specifically for the Card payment method component.
   *
   * @param checkoutComponents The [CheckoutComponents] instance used to initialize the component.
   *                          This should be a previously created instance from [createComponents].
   * @param specificOptions Optional component-specific configuration options. If not provided,
   *                       default options will be used. Can be used to customize Card component behavior,
   *                       such as card validation rules, appearance, or input requirements.
   * @return A [PaymentMethodComponent] configured for [PaymentMethodName.Card]
   *
   * @see CheckoutComponents.create
   * @see PaymentMethodName.Card
   * @see ComponentOption
   *
   * @return A [PaymentMethodComponent] configured for [PaymentMethodName.Card].
   */
  fun createCardPaymentMethodComponent(
    checkoutComponents: CheckoutComponents,
    specificOptions: ComponentOption? = null,
  ): PaymentMethodComponent = checkoutComponents.create(
    componentName = PaymentMethodName.Card,
    specificOptions = specificOptions,
  )

  /**
   * Creates a [PaymentMethodComponent] specifically for the Google Pay payment method component.
   *
   * @param checkoutComponents The [CheckoutComponents] instance used to initialize the component.
   *                          This should be a previously created instance from [createComponents].
   * @param specificOptions Optional component-specific configuration options. If not provided,
   *                       default options will be used. Can be used to customize Google Pay component behavior,
   *                       such as card validation rules, appearance, or input requirements.
   * @return A [PaymentMethodComponent] configured for [PaymentMethodName.GooglePay]
   *
   * @see CheckoutComponents.create
   * @see PaymentMethodName.GooglePay
   * @see ComponentOption
   *
   * @return A [PaymentMethodComponent] configured for [PaymentMethodName.GooglePay].
   */
  fun createGooglePayPaymentMethodComponent(
    checkoutComponents: CheckoutComponents,
    specificOptions: ComponentOption? = null,
  ): PaymentMethodComponent = checkoutComponents.create(
    componentName = PaymentMethodName.GooglePay,
    specificOptions = specificOptions,
  )

  fun createTabbyPaymentMethodComponent(
    checkoutComponents: CheckoutComponents,
    specificOptions: ComponentOption? = null,
  ): PaymentMethodComponent = checkoutComponents.create(
    specificOptions = specificOptions,
    componentName = Tabby.NAME,
  )

  fun createTamaraPaymentMethodComponent(
    checkoutComponents: CheckoutComponents,
    specificOptions: ComponentOption? = null,
  ): PaymentMethodComponent = checkoutComponents.create(
    componentName = Tamara.NAME,
    specificOptions = specificOptions,
  )

  /**
   * Submits the payment session data to the repository to finalize the payment process.
   *
   * @param sessionData The session data containing payment information to be submitted.
   * @param settings The user-defined settings used to determine the environment.
   * @param amount The transaction amount.
   *
   * @return An [ApiCallResult] indicating the outcome of the submission, including result details on success.
   */
  suspend fun handleSubmit(
    sessionData: String,
    settings: Settings,
    amount: Int = 99999,
  ): ApiCallResult {
    val paymentSessionId = this.paymentSessionId ?: return ApiCallResult.Failure

    val response = repository.submitPaymentSession(
      environment = settings.environment,
      submitPaymentSession = SubmitPaymentSession(
        sessionData = sessionData,
        amount = amount,
      ),
      paymentSessionId = paymentSessionId,
      baseUrlPrefix = resolveBaseUrlPrefix(settings.environment),
    )

    if (response.error != null) return ApiCallResult.Failure

    return ApiCallResult.Success(
      PaymentSessionSubmissionResult(
        id = response.id,
        type = response.type,
        status = response.status,
        action = response.action,
        declineReason = response.declineReason,
      ),
    )
  }

  /**
   * Cleans up the checkout component instance when the component is no longer needed.
   *
   * This function should be called when the hosting activity or view model is destroyed to ensure
   * proper resource cleanup and prevent memory leaks. It clears the internal reference to the
   * [CheckoutComponents] instance.
   */
  fun onCleared() {
    checkoutComponent = null
    paymentSessionId = null
  }

  /**
   * Resolves the merchant-specific subdomain (MSSD) prefix required by the SDK's [CheckoutComponentConfiguration].
   *
   * Derived here from the environment's client id for sample-app convenience. A real integration supplies the
   * merchant's own prefix instead. The same value is also applied to the create/submit payment-session host so
   * the session is created on the host the SDK routes to.
   */
  private fun resolveBaseUrlPrefix(environment: Environment): String = when (environment) {
    Environment.SANDBOX -> BuildConfig.SANDBOX_CLIENT_ID
    Environment.PRODUCTION -> BuildConfig.PRODUCTION_CLIENT_ID
  }.toMssdPrefix()

  private fun createGooglePlayFlowCoordinator(
    context: Context,
    settings: Settings,
  ): GooglePayFlowCoordinator? {
    val isGooglePayComponent = settings.component == Components.GooglePay
    val isFlowWithGooglePay = settings.component == Components.Flow &&
      PaymentMethods.GooglePay in settings.paymentMethods

    return if (isGooglePayComponent || isFlowWithGooglePay) {
      GooglePayFlowCoordinator(
        context = context,
        handleActivityResult = ::handleActivityResult,
      )
    } else {
      null
    }
  }

  private fun enablePaymentMethod(
    settings: Settings,
    storedCardSettings: StoredCardSettings,
  ): List<String> {
    val methods = if (settings.component == Components.Flow) {
      settings.paymentMethods.map { it.name.lowercase() }.toMutableList()
    } else {
      mutableListOf(settings.component.name.lowercase())
    }
    if (storedCardSettings.enabled && STORED_CARD_METHOD !in methods) {
      methods += STORED_CARD_METHOD
    }
    return methods
  }

  private fun buildPaymentMethodConfiguration(
    storedCardSettings: StoredCardSettings,
  ): PaymentMethodConfiguration? {
    if (!storedCardSettings.enabled) {
      return null
    }
    return PaymentMethodConfiguration(
      storedCard = StoredCardConfiguration(customerId = storedCardSettings.customerId),
    )
  }

  private fun buildAddress(country: String) = Address(
    country = country,
    addressLine1 = "addressLine1",
    addressLine2 = "addressLine2",
    city = "city",
    state = "state",
    zip = "zip",
  )

  private fun buildAddressAndPhone(country: String) = AddressAndPhoneNumber(
    address = buildAddress(country),
  )

  private fun buildCustomer(country: String, email: String, phoneNumber: String): Customer {
    val dialingCode = Country.fromIso3166Alpha2(country)?.dialingCode.orEmpty()
    return Customer(
      email = email.takeIf { it.isNotBlank() },
      name = "customerName",
      phone = phoneNumber
        .takeIf { it.isNotBlank() }
        ?.let { Phone(number = it, countryCode = "+$dialingCode") },
    )
  }

  private fun handleActivityResult(resultCode: Int, data: String) {
    checkoutComponent?.handleActivityResult(resultCode, data)
  }

  private companion object {
    const val STORED_CARD_METHOD = "stored_card"
  }
}
