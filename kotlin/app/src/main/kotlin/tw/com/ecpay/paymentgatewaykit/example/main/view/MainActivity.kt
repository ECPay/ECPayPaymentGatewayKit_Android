package tw.com.ecpay.paymentgatewaykit.example.main.view

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import androidx.databinding.DataBindingUtil
import tw.com.ecpay.paymentgatewaykit.example.R
import tw.com.ecpay.paymentgatewaykit.example.databinding.PgSdkExampleActivityMainBinding
import tw.com.ecpay.paymentgatewaykit.example.main.view.fragment.GatewaySDKFragment
import tw.com.ecpay.paymentgatewaykit.example.util.AlertUtil
import tw.com.ecpay.paymentgatewaykit.example.util.LogUtil
import tw.com.ecpay.paymentgatewaykit.manager.CallbackStatus
import tw.com.ecpay.paymentgatewaykit.manager.CreatePaymentCallbackData
import tw.com.ecpay.paymentgatewaykit.manager.ExternalPaymentType
import tw.com.ecpay.paymentgatewaykit.manager.IntentField
import tw.com.ecpay.paymentgatewaykit.manager.OrderInfoPaymentType
import tw.com.ecpay.paymentgatewaykit.manager.PaymentkitManager
import tw.com.ecpay.paymentgatewaykit.manager.util.ExternalPaymentUtil
import tw.com.ecpay.paymentgatewaykit.manager.util.UIManager
import tw.com.ecpay.paymentgatewaykit.manager.util.UIViewGroupComponent

class MainActivity : AppCompatActivity() {

    private lateinit var binding: PgSdkExampleActivityMainBinding

    private var activityResultLauncher: ActivityResultLauncher<Intent>? = null

    public override fun onCreate(savedInstanceState: Bundle?) {
        UIManager.activityEnableEdgeToEdge(this)
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(
            this,
            R.layout.pg_sdk_example_activity_main
        )

        initView()

        supportFragmentManager.beginTransaction()
            .replace(
                R.id.frameLayout,
                GatewaySDKFragment.newInstance(),
                GatewaySDKFragment.FRAGMENT_TAG_NAME
            )
            .commit()
        val isSetSuccess = PaymentkitManager.setAppIdentifier(this, "123")
        if (isSetSuccess) {
            initActivityResultLauncher()
            handleDeepLink(intent)
        }
    }

    private fun initView() {
        if (UIManager.isEnableEdgeToEdge()) {
            UIManager.setEdgeToEdgeListener(
                this,
                window.decorView,
                UIViewGroupComponent(binding.topView, binding.topLeftView, binding.topRightView),
                binding.bottomView,
                binding.leftView,
                binding.rightView
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun initActivityResultLauncher() {
        activityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val extras = result.data?.extras
                if (extras != null) {
                    val createPaymentCallbackData = BundleCompat.getSerializable(
                        extras,
                        IntentField.FIELD_CALLBACK_DATA,
                        CreatePaymentCallbackData::class.java
                    )
                    if (createPaymentCallbackData != null) {
                        PaymentkitManager.createPaymentResult(
                            this,
                            result.resultCode,
                            result.data,
                            ::createPaymentCallbackHandle
                        )
                    }
                }
            }
        }
    }

    private fun handleDeepLink(intent: Intent) {
        val uri = intent.data ?: return
        val type = ExternalPaymentType.fromHost(uri.host) ?: return

        when (type) {
            ExternalPaymentType.TWQR,
            ExternalPaymentType.GWPAY -> PaymentkitManager.getPaymentResult(
                this,
                uri.toString(),
                activityResultLauncher,
                ::createPaymentCallbackHandle
            )

            else -> Unit
        }
    }

    private fun createPaymentCallbackHandle(callbackData: CreatePaymentCallbackData) {
        val externalPaymentUtil = ExternalPaymentUtil(this)
        val orderInfo = callbackData.orderInfo ?: return
        val orderInfoPaymentType = externalPaymentUtil.getPaymentType(orderInfo.paymentType)
        val emptyListener = DialogInterface.OnClickListener { _, _ -> }

        when (callbackData.callbackStatus) {
            CallbackStatus.Success -> {
                if (callbackData.rtnCode == 1) {
                    val sb = StringBuilder()
                    sb.append("PaymentType:").append(NL)
                    sb.append(orderInfoPaymentType).append(NL)
                    sb.append("PlatformID:").append(NL)
                    sb.append(callbackData.platformID).append(NL)
                    sb.append("MerchantID:").append(NL)
                    sb.append(callbackData.merchantID).append(NL)
                    sb.append("CustomField:").append(NL)
                    sb.append(callbackData.customField).append(NL)
                    sb.append(NL)
                    sb.append("OrderInfo.MerchantTradeNo").append(NL)
                    sb.append(orderInfo.merchantTradeNo).append(NL)
                    sb.append("OrderInfo.TradeDate").append(NL)
                    sb.append(orderInfo.tradeDate).append(NL)
                    sb.append("OrderInfo.TradeNo").append(NL)
                    sb.append(orderInfo.tradeNo).append(NL)
                    sb.append("OrderInfo.TradeAmt").append(NL)
                    sb.append(orderInfo.tradeAmt).append(NL)
                    sb.append("OrderInfo.PaymentType").append(NL)
                    sb.append(orderInfo.paymentType).append(NL)
                    sb.append("OrderInfo.ChargeFee").append(NL)
                    sb.append(orderInfo.chargeFee).append(NL)
                    sb.append("OrderInfo.ProcessFee").append(NL)
                    sb.append(orderInfo.processFee).append(NL)
                    sb.append("OrderInfo.TradeStatus").append(NL)
                    sb.append(orderInfo.tradeStatus)

                    val orderPaymentTypeString = orderInfo.paymentType
                    val cardInfo = callbackData.cardInfo
                    if (orderPaymentTypeString.equals(OrderInfoPaymentType.Credit.name, ignoreCase = true) && cardInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("CardInfo.AuthCode").append(NL)
                        sb.append(cardInfo.authCode).append(NL)
                        sb.append("CardInfo.Gwsr").append(NL)
                        sb.append(cardInfo.gwsr).append(NL)
                        sb.append("CardInfo.ProcessDate").append(NL)
                        sb.append(cardInfo.processDate).append(NL)
                        sb.append("CardInfo.Amount").append(NL)
                        sb.append(cardInfo.amount).append(NL)
                        sb.append("CardInfo.Eci").append(NL)
                        sb.append(cardInfo.eci).append(NL)
                        sb.append("CardInfo.Card6No").append(NL)
                        sb.append(cardInfo.card6No).append(NL)
                        sb.append("CardInfo.Card4No").append(NL)
                        sb.append(cardInfo.card4No)

                        sb.append(NL)
                        sb.append("CardInfo.RedDan").append(NL)
                        sb.append(cardInfo.redDan).append(NL)
                        sb.append("CardInfo.RedDeAmt").append(NL)
                        sb.append(cardInfo.redDeAmt).append(NL)
                        sb.append("CardInfo.RedOkAmt").append(NL)
                        sb.append(cardInfo.redOkAmt).append(NL)
                        sb.append("CardInfo.RedYet").append(NL)
                        sb.append(cardInfo.redYet)

                        sb.append(NL)
                        sb.append("CardInfo.Stage").append(NL)
                        sb.append(cardInfo.stage).append(NL)
                        sb.append("CardInfo.Stast").append(NL)
                        sb.append(cardInfo.stast).append(NL)
                        sb.append("CardInfo.Staed").append(NL)
                        sb.append(cardInfo.staed)

                        if (!cardInfo.periodType.isNullOrEmpty()) {
                            sb.append(NL)
                            sb.append("CardInfo.PeriodType").append(NL)
                            sb.append(cardInfo.periodType)
                        }
                        sb.append(NL)
                        sb.append("CardInfo.Frequency").append(NL)
                        sb.append(cardInfo.frequency).append(NL)
                        sb.append("CardInfo.ExecTimes").append(NL)
                        sb.append(cardInfo.execTimes).append(NL)
                        sb.append("CardInfo.PeriodAmount").append(NL)
                        sb.append(cardInfo.periodAmount).append(NL)
                        sb.append("CardInfo.TotalSuccessTimes").append(NL)
                        sb.append(cardInfo.totalSuccessTimes).append(NL)
                        sb.append("CardInfo.TotalSuccessAmount").append(NL)
                        sb.append(cardInfo.totalSuccessAmount)
                    }

                    val atmInfo = callbackData.atmInfo
                    if (orderInfoPaymentType == OrderInfoPaymentType.ATM && atmInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("ATMInfo.BankCode").append(NL)
                        sb.append(atmInfo.bankCode).append(NL)
                        sb.append("ATMInfo.vAccount").append(NL)
                        sb.append(atmInfo.getvAccount()).append(NL)
                        sb.append("ATMInfo.ExpireDate").append(NL)
                        sb.append(atmInfo.expireDate)
                    }

                    val cvsInfo = callbackData.cvsInfo
                    if (orderInfoPaymentType == OrderInfoPaymentType.CVS && cvsInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("CVSInfo.PaymentNo").append(NL)
                        sb.append(cvsInfo.paymentNo).append(NL)
                        sb.append("CVSInfo.ExpireDate").append(NL)
                        sb.append(cvsInfo.expireDate).append(NL)
                        sb.append("CVSInfo.PaymentURL").append(NL)
                        sb.append(cvsInfo.paymentURL)
                    }

                    val barcodeInfo = callbackData.barcodeInfo
                    if (orderInfoPaymentType == OrderInfoPaymentType.BARCODE && barcodeInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("BarcodeInfo.ExpireDate").append(NL)
                        sb.append(barcodeInfo.expireDate).append(NL)
                        sb.append("BarcodeInfo.Barcode1").append(NL)
                        sb.append(barcodeInfo.barcode1).append(NL)
                        sb.append("BarcodeInfo.Barcode2").append(NL)
                        sb.append(barcodeInfo.barcode2).append(NL)
                        sb.append("BarcodeInfo.Barcode3").append(NL)
                        sb.append(barcodeInfo.barcode3)
                    }

                    val coBrandingInfoList = callbackData.coBrandingInfo
                    if (coBrandingInfoList != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("CoBrandingInfo Size：")
                        sb.append(coBrandingInfoList.size)
                        sb.append(NL)
                        coBrandingInfoList.forEachIndexed { i, coBrandingInfo ->
                            sb.append("CoBrandingInfo[$i].CoBrandingCode").append(NL)
                            sb.append(coBrandingInfo.CoBrandingCode).append(NL)
                            sb.append("CoBrandingInfo[$i].Comment").append(NL)
                            sb.append(coBrandingInfo.Comment)
                        }
                    }

                    val bnplInfo = callbackData.bnplInfo
                    if (bnplInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("BnplInfo.Installment").append(NL)
                        sb.append(bnplInfo.installment).append(NL)
                        sb.append("BnplInfo.ChooseSubPayment").append(NL)
                        sb.append(bnplInfo.chooseSubPayment).append(NL)
                        sb.append("BnplInfo.BNPLTradeNo").append(NL)
                        sb.append(bnplInfo.getBNPLTradeNo())
                    }

                    val twqrInfo = callbackData.createPaymentTWQRInfo
                    if (twqrInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("TWQRInfo.RedirectURL").append(NL)
                        sb.append(twqrInfo.RedirectURL)
                    }

                    val ecpayInfo = callbackData.createPaymentECPayInfo
                    if (ecpayInfo != null) {
                        sb.append(NL)
                        sb.append(NL)
                        sb.append("ECPayInfo.QRCode").append(NL)
                        sb.append(ecpayInfo.QRCode)
                    }

                    AlertUtil.showAlertDialog(this, "提醒您", sb.toString(), emptyListener, "確定")
                    LogUtil.log("Callback Success")
                } else {
                    val sb = StringBuilder()
                    sb.append(callbackData.rtnCode)
                    sb.append(NL)
                    sb.append(callbackData.rtnMsg)

                    AlertUtil.showAlertDialog(this, "提醒您", sb.toString(), emptyListener, "確定")
                }
            }

            CallbackStatus.Fail -> AlertUtil.showAlertDialog(
                this,
                "提醒您",
                "Fail Code=" + callbackData.rtnCode + ", Msg=" + callbackData.rtnMsg,
                emptyListener,
                "確定"
            )

            CallbackStatus.Cancel -> AlertUtil.showAlertDialog(this, "提醒您", "交易取消", emptyListener, "確定")

            CallbackStatus.Exit -> AlertUtil.showAlertDialog(this, "提醒您", "離開", emptyListener, "確定")

            else -> Unit
        }
    }

    private companion object {
        const val NL = "\r\n"
    }
}