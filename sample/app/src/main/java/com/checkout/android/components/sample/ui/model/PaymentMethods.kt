package com.checkout.android.components.sample.ui.model

/**
 * Represents the available payment methods for [Components.Flow].
 *
 * @property Card Standard credit or debit card payments.
 * @property GooglePay Mobile payments through the Google Pay digital wallet.
 * @property Tabby Buy-now-pay-later APM via redirect flow.
 * @property Tamara Buy-now-pay-later APM via redirect flow.
 * @property Ideal iDEAL redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property Knet KNET redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property Eps EPS redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property Alma Alma redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property Benefit Benefit redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property Multibanco Multibanco redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property P24 Przelewy24 redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property QPay QPay redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property MobilePay MobilePay redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 * @property Vipps Vipps redirect APM. Must be enabled on the processing channel of your Checkout.com account to process successfully.
 */
enum class PaymentMethods {
  Card,
  GooglePay,
  Tabby,
  Tamara,
  Ideal,
  Knet,
  Eps,
  Alma,
  Benefit,
  Multibanco,
  P24,
  QPay,
  MobilePay,
  Vipps,
}
