package com.checkout.android.components.sample.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.checkout.android.components.sample.R
import com.checkout.android.components.sample.extension.addOrRemove
import com.checkout.android.components.sample.extension.displayName
import com.checkout.android.components.sample.ui.components.HEADER_VERTICAL_PADDING
import com.checkout.android.components.sample.ui.components.HORIZONTAL_ARRANGEMENT
import com.checkout.android.components.sample.ui.components.LAZY_COLUMN_PADDING
import com.checkout.android.components.sample.ui.components.MultiSelectMenu
import com.checkout.android.components.sample.ui.components.MultiSelectionList
import com.checkout.android.components.sample.ui.components.PrimaryExpandableRow
import com.checkout.android.components.sample.ui.components.ROW_VERTICAL_PADDING
import com.checkout.android.components.sample.ui.components.SampleEmailOutlinedTextField
import com.checkout.android.components.sample.ui.components.SampleNumberOutlinedTextField
import com.checkout.android.components.sample.ui.components.SampleOutlineTextField
import com.checkout.android.components.sample.ui.components.SecondaryDropdownRow
import com.checkout.android.components.sample.ui.components.SecondaryExpandableRow
import com.checkout.android.components.sample.ui.components.SingleSelectMenu
import com.checkout.android.components.sample.ui.components.StatefulDropdownRow
import com.checkout.android.components.sample.ui.components.SwitchRow
import com.checkout.android.components.sample.ui.model.AddressConfigList
import com.checkout.android.components.sample.ui.model.AdvancedSettings
import com.checkout.android.components.sample.ui.model.AppearanceList
import com.checkout.android.components.sample.ui.model.BillingCountryList
import com.checkout.android.components.sample.ui.model.CardSchemeList
import com.checkout.android.components.sample.ui.model.CardTypesList
import com.checkout.android.components.sample.ui.model.CardholderPositionList
import com.checkout.android.components.sample.ui.model.ComponentList
import com.checkout.android.components.sample.ui.model.Components
import com.checkout.android.components.sample.ui.model.CurrencyList
import com.checkout.android.components.sample.ui.model.EnvironmentList
import com.checkout.android.components.sample.ui.model.GooglePayCardSchemeList
import com.checkout.android.components.sample.ui.model.GooglePayCardTypesList
import com.checkout.android.components.sample.ui.model.Localizations
import com.checkout.android.components.sample.ui.model.PaymentActionList
import com.checkout.android.components.sample.ui.model.PaymentMethodsList
import com.checkout.android.components.sample.ui.model.RegionPresetList
import com.checkout.android.components.sample.ui.model.RememberMeSettings
import com.checkout.android.components.sample.ui.model.Settings
import com.checkout.android.components.sample.ui.model.StoredCardDisplayModeList
import com.checkout.android.components.sample.ui.model.StoredCardSettings
import com.checkout.android.components.sample.ui.model.SubmitPaymentHandler
import com.checkout.android.components.sample.ui.model.SubmitPaymentList
import com.checkout.android.components.sample.ui.theme.CheckoutComponentSampleTheme

@Composable
fun SettingsScreen(
  settings: Settings,
  advancedSettings: AdvancedSettings,
  rememberMeSettings: RememberMeSettings,
  storedCardSettings: StoredCardSettings,
  onUpdated: (Settings) -> Unit,
  onUpdateAdvancedSettings: (AdvancedSettings) -> Unit,
  onUpdateRememberMeSettings: (RememberMeSettings) -> Unit,
  onUpdateStoredCardSettings: (StoredCardSettings) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier
      .padding(horizontal = LAZY_COLUMN_PADDING, vertical = LAZY_COLUMN_PADDING)
      .fillMaxSize(),
  ) {
    item {
      BasicSettingsContent(settings = settings, onUpdated = onUpdated)
    }

    item {
      AdvancedSettingsContent(
        advancedSettings = advancedSettings,
        onUpdated = onUpdateAdvancedSettings,
      )
    }

    item {
      RememberMeSettingsContent(
        rememberMeSettings = rememberMeSettings,
        onUpdated = onUpdateRememberMeSettings,
      )
    }

    item {
      StoredCardSettingsContent(
        storedCardSettings = storedCardSettings,
        onUpdated = onUpdateStoredCardSettings,
      )
    }
  }
}

@Composable
fun BasicSettingsContent(
  settings: Settings,
  modifier: Modifier = Modifier,
  onUpdated: (Settings) -> Unit = {},
) {
  Column(
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = ROW_VERTICAL_PADDING),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(HORIZONTAL_ARRANGEMENT),
    ) {
      Text(
        text = stringResource(R.string.label_component),
        modifier = Modifier,
        style = MaterialTheme.typography.bodyLarge,
      )

      SingleSelectMenu(
        options = ComponentList,
        selectedOption = settings.component,
        onOptionSelected = { component ->
          onUpdated(settings.copy(component = component))
        },
      )

      if (settings.component == Components.Flow) {
        Text(
          text = stringResource(R.string.label_with),
          style = MaterialTheme.typography.bodyLarge,
        )

        MultiSelectMenu(
          options = PaymentMethodsList,
          selectedOptions = settings.paymentMethods.toSet(),
          onOptionToggled = { option ->
            val paymentMethodsSelection = settings.paymentMethods.addOrRemove(option)

            onUpdated(settings.copy(paymentMethods = paymentMethodsSelection))
          },
        )
      }
    }

    StatefulDropdownRow(
      stringResource(R.string.label_region_preset),
      RegionPresetList,
      settings.preset,
    ) { preset -> onUpdated(preset.applyTo(settings)) }

    StatefulDropdownRow(
      stringResource(R.string.label_environment),
      EnvironmentList,
      settings.environment,
    ) { environment -> onUpdated(settings.copy(environment = environment)) }

    StatefulDropdownRow(
      stringResource(R.string.label_appearance),
      AppearanceList,
      settings.appearance,
    ) { onUpdated(settings.copy(appearance = it)) }

    StatefulDropdownRow(
      stringResource(R.string.label_locale),
      Localizations,
      settings.locale,
    ) { localeSelection -> onUpdated(settings.copy(locale = localeSelection)) }

    StatefulDropdownRow(
      stringResource(R.string.label_ps_locale),
      Localizations,
      settings.psLocale,
    ) { localeSelection -> onUpdated(settings.copy(psLocale = localeSelection)) }

    PaymentSessionSetupContent(
      settings = settings,
      onUpdated = onUpdated,
    )
  }
}

@Composable
fun PaymentSessionSetupContent(
  settings: Settings,
  modifier: Modifier = Modifier,
  onUpdated: (Settings) -> Unit = {},
) {
  PrimaryExpandableRow(
    label = stringResource(R.string.label_payment_session_setup),
    isExpanded = settings.psSetupExpanded,
    onExpanded = { onUpdated(settings.copy(psSetupExpanded = it)) },
  ) {
    Column(
      modifier = modifier.padding(start = HEADER_VERTICAL_PADDING),
      verticalArrangement = Arrangement.spacedBy(ROW_VERTICAL_PADDING),
    ) {
      val latestSettings = rememberUpdatedState(settings)

      StatefulDropdownRow(
        stringResource(R.string.label_currency),
        CurrencyList,
        settings.psCurrency,
      ) { currency -> onUpdated(latestSettings.value.copy(psCurrency = currency)) }

      StatefulDropdownRow(
        stringResource(R.string.label_billing_country),
        BillingCountryList,
        settings.psCountry,
      ) { country -> onUpdated(latestSettings.value.copy(psCountry = country)) }

      SampleEmailOutlinedTextField(
        label = stringResource(R.string.label_session_email),
        currentValue = settings.psEmail,
        modifier = Modifier.fillMaxWidth(),
        onValueChange = { onUpdated(latestSettings.value.copy(psEmail = it)) },
      )

      SampleNumberOutlinedTextField(
        label = stringResource(R.string.label_session_phone_number),
        currentValue = settings.psPhoneNumber,
        modifier = Modifier.fillMaxWidth(),
        onValueChange = { onUpdated(latestSettings.value.copy(psPhoneNumber = it)) },
      )
    }
  }
}

@Composable
fun AdvancedSettingsContent(
  advancedSettings: AdvancedSettings,
  onUpdated: (AdvancedSettings) -> Unit,
) {
  PrimaryExpandableRow(
    label = stringResource(R.string.label_advanced_features),
    isExpanded = advancedSettings.advancedSettingsExpanded,
    onExpanded = { onUpdated(advancedSettings.copy(advancedSettingsExpanded = it)) },
  ) {
    Column(modifier = Modifier.padding(start = HEADER_VERTICAL_PADDING)) {
      SwitchRow(
        stringResource(R.string.label_show_card_pay_button),
        advancedSettings.showCardPayButton,
      ) { onUpdated(advancedSettings.copy(showCardPayButton = it)) }

      SecondaryDropdownRow(
        stringResource(R.string.label_payment_button_action),
        PaymentActionList,
        advancedSettings.paymentAction,
      ) { onUpdated(advancedSettings.copy(paymentAction = it)) }

      SecondaryDropdownRow(
        stringResource(R.string.label_display_cardholder_name),
        CardholderPositionList,
        advancedSettings.displayCardHolder,
      ) { onUpdated(advancedSettings.copy(displayCardHolder = it)) }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_card_accepted_schemes),
      ) {
        MultiSelectionList(
          options = CardSchemeList,
          selectedOptions = advancedSettings.cardAcceptedScheme,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes =
            advancedSettings.cardAcceptedScheme.addOrRemove(selectedScheme)
          onUpdated(advancedSettings.copy(cardAcceptedScheme = cardSchemes))
        }
      }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_google_pay_accepted_schemes),
      ) {
        MultiSelectionList(
          options = GooglePayCardSchemeList,
          selectedOptions = advancedSettings.googlePayAcceptedScheme,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes =
            advancedSettings.googlePayAcceptedScheme.addOrRemove(selectedScheme)
          onUpdated(advancedSettings.copy(googlePayAcceptedScheme = cardSchemes))
        }
      }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_remember_me_accepted_schemes),
      ) {
        MultiSelectionList(
          options = CardSchemeList,
          selectedOptions = advancedSettings.rememberMeAcceptedScheme,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes =
            advancedSettings.rememberMeAcceptedScheme.addOrRemove(selectedScheme)
          onUpdated(advancedSettings.copy(rememberMeAcceptedScheme = cardSchemes))
        }
      }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_card_accepted_types),
      ) {
        MultiSelectionList(
          options = CardTypesList,
          selectedOptions = advancedSettings.cardAcceptedTypes,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes = advancedSettings.cardAcceptedTypes.addOrRemove(selectedScheme)
          onUpdated(advancedSettings.copy(cardAcceptedTypes = cardSchemes))
        }
      }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_google_pay_accepted_types),
      ) {
        MultiSelectionList(
          options = GooglePayCardTypesList,
          selectedOptions = advancedSettings.googlePayAcceptedTypes,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes =
            advancedSettings.googlePayAcceptedTypes.addOrRemove(selectedScheme)
          onUpdated(advancedSettings.copy(googlePayAcceptedTypes = cardSchemes))
        }
      }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_remember_me_accepted_types),
      ) {
        MultiSelectionList(
          options = CardTypesList,
          selectedOptions = advancedSettings.rememberMeAcceptedTypes,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes =
            advancedSettings.rememberMeAcceptedTypes.addOrRemove(selectedScheme)
          onUpdated(advancedSettings.copy(rememberMeAcceptedTypes = cardSchemes))
        }
      }

      SecondaryDropdownRow(
        stringResource(R.string.label_submit_payment),
        SubmitPaymentList,
        advancedSettings.submitPayment,
      ) { handler ->
        val showAmount =
          if (handler == SubmitPaymentHandler.SDK) false else advancedSettings.showUpdateAmountView
        onUpdated(
          advancedSettings.copy(
            submitPayment = handler,
            showUpdateAmountView = showAmount,
          ),
        )
      }

      if (advancedSettings.submitPayment == SubmitPaymentHandler.HandleSubmit) {
        SwitchRow(
          stringResource(R.string.label_show_update_amount_view),
          advancedSettings.showUpdateAmountView,
        ) { onUpdated(advancedSettings.copy(showUpdateAmountView = it)) }
      }

      SecondaryDropdownRow(
        stringResource(R.string.label_custom_button_type),
        PaymentActionList,
        advancedSettings.customButtonType,
      ) { onUpdated(advancedSettings.copy(customButtonType = it)) }

      SecondaryDropdownRow(
        stringResource(R.string.label_address_config),
        AddressConfigList,
        advancedSettings.addressConfiguration,
        displayText = { it.displayName() },
        selectedDisplayText = { it.displayName() },
      ) { onUpdated(advancedSettings.copy(addressConfiguration = it)) }

      SwitchRow(
        stringResource(R.string.label_show_handle_tap),
        advancedSettings.showHandleTapConfiguration,
      ) { onUpdated(advancedSettings.copy(showHandleTapConfiguration = it)) }

      SwitchRow(
        stringResource(R.string.label_include_risk_data_in_tokenization),
        advancedSettings.includeRiskDataInTokenization,
      ) { onUpdated(advancedSettings.copy(includeRiskDataInTokenization = it)) }
    }
  }
}

@Composable
fun RememberMeSettingsContent(
  rememberMeSettings: RememberMeSettings,
  modifier: Modifier = Modifier,
  onUpdated: (RememberMeSettings) -> Unit = {},
) {
  PrimaryExpandableRow(
    label = stringResource(R.string.label_rememberme_configuration),
    isExpanded = rememberMeSettings.rememberMeSettingsExpanded,
    onExpanded = { onUpdated(rememberMeSettings.copy(rememberMeSettingsExpanded = it)) },
  ) {
    Column(
      modifier = modifier.padding(start = HEADER_VERTICAL_PADDING),
      verticalArrangement = Arrangement.spacedBy(ROW_VERTICAL_PADDING),
    ) {
      SwitchRow(
        stringResource(R.string.label_rememberme_enable),
        rememberMeSettings.enableRememberMe,
      ) { onUpdated(rememberMeSettings.copy(enableRememberMe = it)) }

      AnimatedVisibility(
        visible = rememberMeSettings.enableRememberMe,
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(ROW_VERTICAL_PADDING),
        ) {
          SwitchRow(
            stringResource(R.string.label_rememberme_show_pay_button),
            rememberMeSettings.showRememberMePayButton,
          ) { onUpdated(rememberMeSettings.copy(showRememberMePayButton = it)) }

          SampleEmailOutlinedTextField(
            label = stringResource(R.string.label_rememberme_email),
            currentValue = rememberMeSettings.email,
            onValueChange = { onUpdated(rememberMeSettings.copy(email = it)) },
          )
          SampleNumberOutlinedTextField(
            label = stringResource(R.string.label_rememberme_country_code),
            currentValue = rememberMeSettings.countryCode,
            onValueChange = { onUpdated(rememberMeSettings.copy(countryCode = it)) },
          )
          SampleNumberOutlinedTextField(
            label = stringResource(R.string.label_rememberme_phone_number),
            currentValue = rememberMeSettings.phoneNumber,
            onValueChange = { onUpdated(rememberMeSettings.copy(phoneNumber = it)) },
          )
        }
      }
    }
  }
}

@Composable
fun StoredCardSettingsContent(
  storedCardSettings: StoredCardSettings,
  modifier: Modifier = Modifier,
  onUpdated: (StoredCardSettings) -> Unit = {},
) {
  PrimaryExpandableRow(
    label = stringResource(R.string.label_stored_card_configuration),
    isExpanded = storedCardSettings.storedCardSettingsExpanded,
    onExpanded = { onUpdated(storedCardSettings.copy(storedCardSettingsExpanded = it)) },
  ) {
    Column(
      modifier = modifier.padding(start = HEADER_VERTICAL_PADDING),
      verticalArrangement = Arrangement.spacedBy(ROW_VERTICAL_PADDING),
    ) {
      val latestStoredCardSettings = rememberUpdatedState(storedCardSettings)
      SampleOutlineTextField(
        label = stringResource(R.string.label_stored_card_customer_id),
        state = rememberTextFieldState(storedCardSettings.customerId),
        onDone = { onUpdated(latestStoredCardSettings.value.copy(customerId = it)) },
        onValueChange = { onUpdated(latestStoredCardSettings.value.copy(customerId = it)) },
      )

      SecondaryDropdownRow(
        label = stringResource(R.string.label_stored_card_display_mode),
        options = StoredCardDisplayModeList,
        selectedValue = storedCardSettings.displayMode,
        selectedDisplayText = { it.displayName() },
        displayText = { it.displayName() },
      ) { displayMode ->
        onUpdated(storedCardSettings.copy(displayMode = displayMode))
      }

      SwitchRow(
        stringResource(R.string.label_stored_card_capture_cvv),
        storedCardSettings.captureCardCvv,
      ) { onUpdated(storedCardSettings.copy(captureCardCvv = it)) }

      SwitchRow(
        stringResource(R.string.label_stored_card_allow_remove_instrument),
        storedCardSettings.allowRemoveInstrument,
      ) { onUpdated(storedCardSettings.copy(allowRemoveInstrument = it)) }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_stored_card_accepted_schemes),
      ) {
        MultiSelectionList(
          options = CardSchemeList,
          selectedOptions = storedCardSettings.acceptedCardSchemes,
          displayText = { it.displayName() },
        ) { selectedScheme ->
          val cardSchemes =
            storedCardSettings.acceptedCardSchemes.addOrRemove(selectedScheme)
          onUpdated(storedCardSettings.copy(acceptedCardSchemes = cardSchemes))
        }
      }

      SecondaryExpandableRow(
        label = stringResource(R.string.label_stored_card_accepted_types),
      ) {
        MultiSelectionList(
          options = CardTypesList,
          selectedOptions = storedCardSettings.acceptedCardTypes,
          displayText = { it.displayName() },
        ) { selectedType ->
          val cardTypes =
            storedCardSettings.acceptedCardTypes.addOrRemove(selectedType)
          onUpdated(storedCardSettings.copy(acceptedCardTypes = cardTypes))
        }
      }
    }
  }
}

@Preview
@Composable
private fun BasicSettingsContentPreview() {
  CheckoutComponentSampleTheme {
    BasicSettingsContent(Settings())
  }
}

@Preview
@Composable
private fun AdvancedSettingsContentPreview() {
  CheckoutComponentSampleTheme {
    AdvancedSettingsContent(
      advancedSettings = AdvancedSettings(),
      onUpdated = {},
    )
  }
}

@Preview
@Composable
private fun RememberMeSettingsContentPreview() {
  CheckoutComponentSampleTheme {
    RememberMeSettingsContent(rememberMeSettings = RememberMeSettings())
  }
}

@Preview
@Composable
private fun StoredCardSettingsContentPreview() {
  CheckoutComponentSampleTheme {
    StoredCardSettingsContent(storedCardSettings = StoredCardSettings())
  }
}
