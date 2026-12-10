package tw.com.ecpay.paymentgatewaykit.example.main.view;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;
import androidx.databinding.DataBindingUtil;
import java.util.ArrayList;

import tw.com.ecpay.paymentgatewaykit.manager.IntentField;
import tw.com.ecpay.paymentgatewaykit.manager.OrderInfoPaymentType;
import tw.com.ecpay.paymentgatewaykit.manager.util.ExternalPaymentUtil;
import tw.com.ecpay.paymentgatewaykit.example.R;
import tw.com.ecpay.paymentgatewaykit.example.databinding.PgSdkExampleActivityMainBinding;
import tw.com.ecpay.paymentgatewaykit.example.main.view.fragment.GatewaySDKFragment;
import tw.com.ecpay.paymentgatewaykit.example.util.AlertUtil;
import tw.com.ecpay.paymentgatewaykit.example.util.LogUtil;
import tw.com.ecpay.paymentgatewaykit.manager.ExternalPaymentType;
import tw.com.ecpay.paymentgatewaykit.manager.ATMInfo;
import tw.com.ecpay.paymentgatewaykit.manager.BNPLInfo;
import tw.com.ecpay.paymentgatewaykit.manager.BarcodeInfo;
import tw.com.ecpay.paymentgatewaykit.manager.CVSInfo;
import tw.com.ecpay.paymentgatewaykit.manager.CardInfo;
import tw.com.ecpay.paymentgatewaykit.manager.CoBrandingInfo;
import tw.com.ecpay.paymentgatewaykit.manager.CreatePaymentCallbackData;
import tw.com.ecpay.paymentgatewaykit.manager.OrderInfo;
import tw.com.ecpay.paymentgatewaykit.manager.PaymentkitManager;
import tw.com.ecpay.paymentgatewaykit.manager.util.UIManager;
import tw.com.ecpay.paymentgatewaykit.manager.util.UIViewGroupComponent;

public class MainActivity extends AppCompatActivity {

    private PgSdkExampleActivityMainBinding binding;

    private ActivityResultLauncher<Intent> activityResultLauncher;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        UIManager.activityEnableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this,
                R.layout.pg_sdk_example_activity_main);

        initView();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frameLayout,
                        GatewaySDKFragment.newInstance(),
                        GatewaySDKFragment.FRAGMENT_TAG_NAME)
                .commit();
        boolean isSetSuccess = PaymentkitManager.setAppIdentifier(this,"123");
        if (isSetSuccess) {
            initActivityResultLauncher();
            handleDeepLink(getIntent());
        }
    }

    private void initView() {
        if (UIManager.isEnableEdgeToEdge()) {
            UIManager.setEdgeToEdgeListener(
                    this,
                    getWindow().getDecorView(),
                    new UIViewGroupComponent(binding.topView, binding.topLeftView, binding.topRightView),
                    binding.bottomView,
                    binding.leftView,
                    binding.rightView
            );
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleDeepLink(intent);
    }

    private void initActivityResultLauncher() {
        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK) {
                Intent intent = result.getData();
                if (intent != null && intent.getExtras() != null) {
                    CreatePaymentCallbackData createPaymentCallbackData = BundleCompat.getSerializable(intent.getExtras(), IntentField.FIELD_CALLBACK_DATA, CreatePaymentCallbackData.class);
                    if (createPaymentCallbackData != null) {
                        PaymentkitManager.createPaymentResult(this, result.getResultCode(), result.getData(), this::createPaymentCallbackHandle);
                    }
                }
            }
        });
    }

    private void handleDeepLink(Intent intent) {
        Uri uri = intent.getData();
        if (uri == null) {
            return;
        }
        String host = uri.getHost();
        ExternalPaymentType type = ExternalPaymentType.fromHost(host);
        if (type == null) {
            return;
        }

        switch (type) {
            case TWQR:
            case GWPAY:
                PaymentkitManager.getPaymentResult(
                        this,
                        uri.toString(),
                        activityResultLauncher,
                        this::createPaymentCallbackHandle
                );
                break;
        }
    }

    private void createPaymentCallbackHandle(CreatePaymentCallbackData callbackData) {
        ExternalPaymentUtil externalPaymentUtil = new ExternalPaymentUtil(this);
        OrderInfo orderInfo = callbackData.getOrderInfo();
        if (orderInfo != null) {
            OrderInfoPaymentType orderInfoPaymentType = externalPaymentUtil.getPaymentType(orderInfo.getPaymentType());
            switch (callbackData.getCallbackStatus()) {
                case Success:
                    if (callbackData.getRtnCode() == 1) {
                        StringBuffer sb = new StringBuffer();
                        sb.append("PaymentType:");
                        sb.append("\r\n");
                        sb.append(orderInfoPaymentType);
                        sb.append("\r\n");
                        sb.append("PlatformID:");
                        sb.append("\r\n");
                        sb.append(callbackData.getPlatformID());
                        sb.append("\r\n");
                        sb.append("MerchantID:");
                        sb.append("\r\n");
                        sb.append(callbackData.getMerchantID());
                        sb.append("\r\n");
                        sb.append("CustomField:");
                        sb.append("\r\n");
                        sb.append(callbackData.getCustomField());
                        sb.append("\r\n");
                        sb.append("\r\n");
                        sb.append("OrderInfo.MerchantTradeNo");
                        sb.append("\r\n");
                        sb.append(orderInfo.getMerchantTradeNo());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeDate");
                        sb.append("\r\n");
                        sb.append(orderInfo.getTradeDate());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeNo");
                        sb.append("\r\n");
                        sb.append(orderInfo.getTradeNo());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeAmt");
                        sb.append("\r\n");
                        sb.append(orderInfo.getTradeAmt());
                        sb.append("\r\n");
                        sb.append("OrderInfo.PaymentType");
                        sb.append("\r\n");
                        sb.append(orderInfo.getPaymentType());
                        sb.append("\r\n");
                        sb.append("OrderInfo.ChargeFee");
                        sb.append("\r\n");
                        sb.append(orderInfo.getChargeFee());
                        sb.append("\r\n");
                        sb.append("OrderInfo.ProcessFee");
                        sb.append("\r\n");
                        sb.append(orderInfo.getProcessFee());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeStatus");
                        sb.append("\r\n");
                        sb.append(orderInfo.getTradeStatus());
                        String orderPaymentTypeString = orderInfo.getPaymentType();
                        CardInfo cardInfo = callbackData.getCardInfo();
                        if (orderPaymentTypeString.equalsIgnoreCase(OrderInfoPaymentType.Credit.name()) && cardInfo != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("CardInfo.AuthCode");
                            sb.append("\r\n");
                            sb.append(cardInfo.getAuthCode());
                            sb.append("\r\n");
                            sb.append("CardInfo.Gwsr");
                            sb.append("\r\n");
                            sb.append(cardInfo.getGwsr());
                            sb.append("\r\n");
                            sb.append("CardInfo.ProcessDate");
                            sb.append("\r\n");
                            sb.append(cardInfo.getProcessDate());
                            sb.append("\r\n");
                            sb.append("CardInfo.Amount");
                            sb.append("\r\n");
                            sb.append(cardInfo.getAmount());
                            sb.append("\r\n");
                            sb.append("CardInfo.Eci");
                            sb.append("\r\n");
                            sb.append(cardInfo.getEci());
                            sb.append("\r\n");
                            sb.append("CardInfo.Card6No");
                            sb.append("\r\n");
                            sb.append(cardInfo.getCard6No());
                            sb.append("\r\n");
                            sb.append("CardInfo.Card4No");
                            sb.append("\r\n");
                            sb.append(cardInfo.getCard4No());

                            sb.append("\r\n");
                            sb.append("CardInfo.RedDan");
                            sb.append("\r\n");
                            sb.append(cardInfo.getRedDan());
                            sb.append("\r\n");
                            sb.append("CardInfo.RedDeAmt");
                            sb.append("\r\n");
                            sb.append(cardInfo.getRedDeAmt());
                            sb.append("\r\n");
                            sb.append("CardInfo.RedOkAmt");
                            sb.append("\r\n");
                            sb.append(cardInfo.getRedOkAmt());
                            sb.append("\r\n");
                            sb.append("CardInfo.RedYet");
                            sb.append("\r\n");
                            sb.append(cardInfo.getRedYet());

                            sb.append("\r\n");
                            sb.append("CardInfo.Stage");
                            sb.append("\r\n");
                            sb.append(cardInfo.getStage());
                            sb.append("\r\n");
                            sb.append("CardInfo.Stast");
                            sb.append("\r\n");
                            sb.append(cardInfo.getStast());
                            sb.append("\r\n");
                            sb.append("CardInfo.Staed");
                            sb.append("\r\n");
                            sb.append(cardInfo.getStaed());

                            if (cardInfo.getPeriodType() != null && !cardInfo.getPeriodType().isEmpty()) {
                                sb.append("\r\n");
                                sb.append("CardInfo.PeriodType");
                                sb.append("\r\n");
                                sb.append(cardInfo.getPeriodType());
                            }
                            sb.append("\r\n");
                            sb.append("CardInfo.Frequency");
                            sb.append("\r\n");
                            sb.append(cardInfo.getFrequency());
                            sb.append("\r\n");
                            sb.append("CardInfo.ExecTimes");
                            sb.append("\r\n");
                            sb.append(cardInfo.getExecTimes());
                            sb.append("\r\n");
                            sb.append("CardInfo.PeriodAmount");
                            sb.append("\r\n");
                            sb.append(cardInfo.getPeriodAmount());
                            sb.append("\r\n");
                            sb.append("CardInfo.TotalSuccessTimes");
                            sb.append("\r\n");
                            sb.append(cardInfo.getTotalSuccessTimes());
                            sb.append("\r\n");
                            sb.append("CardInfo.TotalSuccessAmount");
                            sb.append("\r\n");
                            sb.append(cardInfo.getTotalSuccessAmount());
                        }

                        ATMInfo atmInfo = callbackData.getAtmInfo();
                        if (orderInfoPaymentType == OrderInfoPaymentType.ATM && atmInfo != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("ATMInfo.BankCode");
                            sb.append("\r\n");
                            sb.append(atmInfo.getBankCode());
                            sb.append("\r\n");
                            sb.append("ATMInfo.vAccount");
                            sb.append("\r\n");
                            sb.append(atmInfo.getvAccount());
                            sb.append("\r\n");
                            sb.append("ATMInfo.ExpireDate");
                            sb.append("\r\n");
                            sb.append(atmInfo.getExpireDate());
                        }
                        CVSInfo cvsInfo = callbackData.getCvsInfo();
                        if (orderInfoPaymentType == OrderInfoPaymentType.CVS && cvsInfo != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("CVSInfo.PaymentNo");
                            sb.append("\r\n");
                            sb.append(cvsInfo.getPaymentNo());
                            sb.append("\r\n");
                            sb.append("CVSInfo.ExpireDate");
                            sb.append("\r\n");
                            sb.append(cvsInfo.getExpireDate());
                            sb.append("\r\n");
                            sb.append("CVSInfo.PaymentURL");
                            sb.append("\r\n");
                            sb.append(cvsInfo.getPaymentURL());
                        }
                        BarcodeInfo barcodeInfo = callbackData.getBarcodeInfo();
                        if (orderInfoPaymentType == OrderInfoPaymentType.BARCODE && barcodeInfo != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.ExpireDate");
                            sb.append("\r\n");
                            sb.append(barcodeInfo.getExpireDate());
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.Barcode1");
                            sb.append("\r\n");
                            sb.append(barcodeInfo.getBarcode1());
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.Barcode2");
                            sb.append("\r\n");
                            sb.append(barcodeInfo.getBarcode2());
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.Barcode3");
                            sb.append("\r\n");
                            sb.append(barcodeInfo.getBarcode3());
                        }
                        ArrayList<CoBrandingInfo> coBrandingInfoArrayList = callbackData.getCoBrandingInfo();
                        if (callbackData.getCoBrandingInfo() != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("CoBrandingInfo Size：");
                            sb.append(coBrandingInfoArrayList.size());
                            sb.append("\r\n");
                            for (int i = 0; i < coBrandingInfoArrayList.size(); i++) {
                                sb.append("CoBrandingInfo[");
                                sb.append(i);
                                sb.append("].CoBrandingCode");
                                sb.append("\r\n");
                                sb.append(coBrandingInfoArrayList.get(i).CoBrandingCode);
                                sb.append("\r\n");
                                sb.append("CoBrandingInfo[");
                                sb.append(i);
                                sb.append("].Comment");
                                sb.append("\r\n");
                                sb.append(coBrandingInfoArrayList.get(i).Comment);
                            }
                        }
                        BNPLInfo bnplInfo = callbackData.getBnplInfo();
                        if (callbackData.getBnplInfo() != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("BnplInfo.Installment");
                            sb.append("\r\n");
                            sb.append(bnplInfo.getInstallment());
                            sb.append("\r\n");
                            sb.append("BnplInfo.ChooseSubPayment");
                            sb.append("\r\n");
                            sb.append(bnplInfo.getChooseSubPayment());
                            sb.append("\r\n");
                            sb.append("BnplInfo.BNPLTradeNo");
                            sb.append("\r\n");
                            sb.append(bnplInfo.getBNPLTradeNo());
                        }
                        if (callbackData.getCreatePaymentTWQRInfo() != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("TWQRInfo.RedirectURL");
                            sb.append("\r\n");
                            sb.append(callbackData.getCreatePaymentTWQRInfo().RedirectURL);
                        }

                        if (callbackData.getCreatePaymentECPayInfo() != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("ECPayInfo.QRCode");
                            sb.append("\r\n");
                            sb.append(callbackData.getCreatePaymentECPayInfo().QRCode);
                        }
                        AlertUtil.showAlertDialog(this, "提醒您", sb.toString(), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        }, "確定");
                        LogUtil.log("Callback Success");
                    } else {
                        StringBuffer sb = new StringBuffer();
                        sb.append(callbackData.getRtnCode());
                        sb.append("\r\n");
                        sb.append(callbackData.getRtnMsg());

                        AlertUtil.showAlertDialog(this, "提醒您", sb.toString(), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        }, "確定");
                    }
                    break;
                case Fail:
                    AlertUtil.showAlertDialog(this, "提醒您", "Fail Code=" + callbackData.getRtnCode() + ", Msg=" + callbackData.getRtnMsg(), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    }, "確定");
                    break;
                case Cancel:
                    AlertUtil.showAlertDialog(this, "提醒您", "交易取消", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    }, "確定");
                    break;
                case Exit:
                    AlertUtil.showAlertDialog(this, "提醒您", "離開", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    }, "確定");
                    break;
            }
        }
    }
}
