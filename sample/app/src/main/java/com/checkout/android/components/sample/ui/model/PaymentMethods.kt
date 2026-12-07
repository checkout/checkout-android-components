package com.checkout.android.components.sample.ui.model

/**
 * Represents the available payment methods for [Components.Flow].
 *
 * @property Card Standard credit or debit card payments.
 * @property GooglePay Mobile payments through the Google Pay digital wallet.
 * @property Tabby Buy-now-pay-later APM via redirect flow.
 * @property Tamara Buy-now-pay-later APM via redirect flow.
 * @property Ideal iDEAL redirect APM. Requires an EUR + NL payment session to be offered.
 * @property Knet KNET redirect APM. Requires a KWD + KW payment session to be offered.
 * @property Eps EPS redirect APM. Requires an EUR + AT payment session to be offered.
 * @property Alma Alma redirect APM. Requires an EUR + FR payment session to be offered.
 * @property Benefit Benefit redirect APM. Requires a BHD + BH payment session to be offered.
 * @property Multibanco Multibanco redirect APM. Requires an EUR + PT payment session to be offered.
 * @property P24 Przelewy24 redirect APM. Requires a PLN + PL payment session to be offered.
 * @property QPay QPay redirect APM. Requires a QAR + QA payment session to be offered.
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
}
