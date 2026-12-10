## 若您有興趣了解站內付2.0的服務，請前往以下網址並填寫資料，我們將派專人與您聯繫
## https://member.ecpay.com.tw/MemberReg/MerchantRegister

# 站內付2.0_Android版

[![Maven Central](https://img.shields.io/maven-central/v/tw.com.ecpay/ECPayPaymentGatewayKit.svg?label=Maven%20Central)](https://central.sonatype.com/search?q=g:tw.com.ecpay%20%20a:ECPayPaymentGatewayKit)


## About

此套件提供手機端的全功能付款功能。

- 整合商家信用卡金流服務
- 消費者直接輸入信用卡號並且付款
- 支援信用卡端 3D驗證流程
- 支援非信用卡付款方式

## Requirements

- Java JDK `17`
- Android Gradle Plugin `8.13.2` (Android Studio Narwhal 3 Feature Drop | 2025.1.3)
- minSdkVersion `21` (Android 5.0)
- targetSdkVersion `36` (Android 16.0)

##  Installation

ECPay Payment SDK公開於[Maven Central](https://central.sonatype.com/)來源庫

採用 `Groovy 語法gradle設定方式`

請於`app/build.gradle`檔案加上dataBinding設定

````gradle
android {
    buildFeatures {
        dataBinding true
    }
}
````
`app/build.gradle`檔案新增dependencies

````gradle
dependencies {
    implementation 'androidx.core:core:1.13.1'
    implementation 'androidx.activity:activity:1.8.2'
    implementation 'androidx.appcompat:appcompat:1.5.1'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    implementation 'com.google.android.material:material:1.1.0'
    implementation 'com.google.code.gson:gson:2.9.0'
    implementation 'com.google.zxing:core:3.3.0'
    
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'

    // ECPay Payment SDK
    implementation 'tw.com.ecpay:ECPayPaymentGatewayKit:1.12.0'
}

````
`project/build.gradle`檔案加入[Maven Central](https://central.sonatype.com/)

````gradle
buildscript {
    repositories {
    	google()
        mavenCentral()
    }
}
````
`AndroidManifest.xml`檔案接收callback資料activity加入intent-filter設定

- TWQR：`ecpay-{MerchantID}-{AppIdentifier}://twqr` 或 `ecpay-{MerchantID}://twqr`
- 綠界Pay：`ecpay-{MerchantID}-{AppIdentifier}://ecpay` 或 `ecpay-{MerchantID}://ecpay`

```xml
<application
    android:allowBackup="false"
    android:icon="@mipmap/ic_launcher"
    android:label="@string/pg_sdk_app_name"
    android:networkSecurityConfig="@xml/network_security_config"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:supportsRtl="true"
    android:theme="@style/AppTheme">

    <activity
        android:name=".main.view.MainActivity"
        android:configChanges="screenSize|smallestScreenSize|orientation|screenLayout|fontScale|density|uiMode"
        android:exported="true"
        android:launchMode="singleTop"
        android:label="@string/pg_sdk_app_name">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />

            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
        <intent-filter>
            <action android:name="android.intent.action.VIEW" />
            <category android:name="android.intent.category.DEFAULT" />
            <category android:name="android.intent.category.BROWSABLE" />
            <data
                android:host="twqr"
                android:scheme="ecpay-2000132-123" />
        </intent-filter>

        <intent-filter>
            <action android:name="android.intent.action.VIEW" />
            <category android:name="android.intent.category.DEFAULT" />
            <category android:name="android.intent.category.BROWSABLE" />
            <data
                android:host="ecpay"
                android:scheme="ecpay-2000132-123" />
        </intent-filter>
    </activity>
</application>
```



## Usage

### Import

<details open>
<summary><b>Java</b></summary>

````java
import tw.com.ecpay.paymentgatewaykit.manager.*
````

</details>


* ### Initialize

初始化SDK, 帶入Activity與環境參數

<details open>
<summary><b>Java</b></summary>

````java
PaymentkitManager.initialize(mActivity, serverType);
````

</details>


#### 環境參數
````
SDK 涵蓋以下環境
* Stage：提供廠商串接測試
* Prod：正式環境
````


* ### CreatePayment
  

產生信用卡刷卡功能

onCreateView

產生 ActivityResult 接收

<details open>
<summary><b>Java</b></summary>

````java
private ActivityResultLauncher<Intent> activityResultLauncher;

activityResultLauncher = mFragment.registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
    @Override
    public void onActivityResult(ActivityResult result) {
        Utility.log("Activity ActivityResultCallback.onActivityResult(), resultCode:" + result.getResultCode());
        createPaymentResult(result.getResultCode(), result.getData());
    }
});
````

</details>

呼叫 createPayment

<details open>
<summary><b>Java</b></summary>

```java
PaymentkitManager.createPayment(mActivity,
        mModel.token.get(),
        languageCode,
        useResultPage,
        mExampleData.getAppStoreName(),
        activityResultLauncher);
```

</details>

createPaymentResult

<details open>
<summary><b>Java</b></summary>

````java
private void createPaymentResult(int resultCode, Intent data) {
    PaymentkitManager.createPaymentResult(mActivity, resultCode, data, new CallbackFunction<CreatePaymentCallbackData>() {
        @Override
        public void callback(CreatePaymentCallbackData callbackData) {
            switch (callbackData.getCallbackStatus()) {
                case Success:
                    if(callbackData.getRtnCode() == 1) {
                        StringBuffer sb = new StringBuffer();
                        sb.append("PaymentType:");
                        sb.append("\r\n");
                        sb.append(getPaymentTypeName(callbackData.getPaymentType()));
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
                        sb.append(callbackData.getOrderInfo().getMerchantTradeNo());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeDate");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getTradeDate());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeNo");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getTradeNo());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeAmt");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getTradeAmt());
                        sb.append("\r\n");
                        sb.append("OrderInfo.PaymentType");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getPaymentType());
                        sb.append("\r\n");
                        sb.append("OrderInfo.ChargeFee");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getChargeFee());
                        sb.append("\r\n");
                        sb.append("OrderInfo.ProcessFee");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getProcessFee());
                        sb.append("\r\n");
                        sb.append("OrderInfo.TradeStatus");
                        sb.append("\r\n");
                        sb.append(callbackData.getOrderInfo().getTradeStatus());

                        if(callbackData.getPaymentType() == PaymentType.CreditCard ||
                                callbackData.getPaymentType() == PaymentType.CreditInstallment ||
                                callbackData.getPaymentType() == PaymentType.PeriodicFixedAmount ||
                                callbackData.getPaymentType() == PaymentType.NationalTravelCard ||
                                callbackData.getPaymentType() == PaymentType.UnionPay ||
                                callbackData.getPaymentType() == PaymentType.FlexibleInstallment) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("CardInfo.AuthCode");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getAuthCode());
                            sb.append("\r\n");
                            sb.append("CardInfo.Gwsr");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getGwsr());
                            sb.append("\r\n");
                            sb.append("CardInfo.ProcessDate");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getProcessDate());
                            sb.append("\r\n");
                            sb.append("CardInfo.Amount");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getAmount());
                            sb.append("\r\n");
                            sb.append("CardInfo.Eci");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getEci());
                            sb.append("\r\n");
                            sb.append("CardInfo.Card6No");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getCard6No());
                            sb.append("\r\n");
                            sb.append("CardInfo.Card4No");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getCard4No());
                        }
                        if(callbackData.getPaymentType() == PaymentType.CreditCard) {
                            sb.append("\r\n");
                            sb.append("CardInfo.RedDan");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getRedDan());
                            sb.append("\r\n");
                            sb.append("CardInfo.RedDeAmt");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getRedDeAmt());
                            sb.append("\r\n");
                            sb.append("CardInfo.RedOkAmt");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getRedOkAmt());
                            sb.append("\r\n");
                            sb.append("CardInfo.RedYet");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getRedYet());
                        }
                        if(callbackData.getPaymentType() == PaymentType.CreditInstallment ||
                                callbackData.getPaymentType() == PaymentType.FlexibleInstallment) {
                            sb.append("\r\n");
                            sb.append("CardInfo.Stage");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getStage());
                            sb.append("\r\n");
                            sb.append("CardInfo.Stast");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getStast());
                            sb.append("\r\n");
                            sb.append("CardInfo.Staed");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getStaed());
                        }
                        if(callbackData.getPaymentType() == PaymentType.PeriodicFixedAmount) {
                            sb.append("\r\n");
                            sb.append("CardInfo.PeriodType");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getPeriodType());
                            sb.append("\r\n");
                            sb.append("CardInfo.Frequency");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getFrequency());
                            sb.append("\r\n");
                            sb.append("CardInfo.ExecTimes");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getExecTimes());
                            sb.append("\r\n");
                            sb.append("CardInfo.PeriodAmount");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getPeriodAmount());
                            sb.append("\r\n");
                            sb.append("CardInfo.TotalSuccessTimes");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getTotalSuccessTimes());
                            sb.append("\r\n");
                            sb.append("CardInfo.TotalSuccessAmount");
                            sb.append("\r\n");
                            sb.append(callbackData.getCardInfo().getTotalSuccessAmount());
                        }

                        if(callbackData.getPaymentType() == PaymentType.ATM) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("ATMInfo.BankCode");
                            sb.append("\r\n");
                            sb.append(callbackData.getAtmInfo().getBankCode());
                            sb.append("\r\n");
                            sb.append("ATMInfo.vAccount");
                            sb.append("\r\n");
                            sb.append(callbackData.getAtmInfo().getvAccount());
                            sb.append("\r\n");
                            sb.append("ATMInfo.ExpireDate");
                            sb.append("\r\n");
                            sb.append(callbackData.getAtmInfo().getExpireDate());
                        }
                        if(callbackData.getPaymentType() == PaymentType.CVS) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("CVSInfo.PaymentNo");
                            sb.append("\r\n");
                            sb.append(callbackData.getCvsInfo().getPaymentNo());
                            sb.append("\r\n");
                            sb.append("CVSInfo.ExpireDate");
                            sb.append("\r\n");
                            sb.append(callbackData.getCvsInfo().getExpireDate());
                            sb.append("\r\n");
                            sb.append("CVSInfo.PaymentURL");
                            sb.append("\r\n");
                            sb.append(callbackData.getCvsInfo().getPaymentURL());
                        }
                        if(callbackData.getPaymentType() == PaymentType.Barcode) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.ExpireDate");
                            sb.append("\r\n");
                            sb.append(callbackData.getBarcodeInfo().getExpireDate());
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.Barcode1");
                            sb.append("\r\n");
                            sb.append(callbackData.getBarcodeInfo().getBarcode1());
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.Barcode2");
                            sb.append("\r\n");
                            sb.append(callbackData.getBarcodeInfo().getBarcode2());
                            sb.append("\r\n");
                            sb.append("BarcodeInfo.Barcode3");
                            sb.append("\r\n");
                            sb.append(callbackData.getBarcodeInfo().getBarcode3());
                        }
                        if (callbackData.getCoBrandingInfo() != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("CoBrandingInfo Size：");
                            sb.append(callbackData.getCoBrandingInfo().size());
                            sb.append("\r\n");
                            for (int i = 0; i < callbackData.getCoBrandingInfo().size(); i++) {
                                sb.append("CoBrandingInfo[");
                                sb.append(i);
                                sb.append("].CoBrandingCode");
                                sb.append("\r\n");
                                sb.append(callbackData.getCoBrandingInfo().get(i).CoBrandingCode);
                                sb.append("\r\n");
                                sb.append("CoBrandingInfo[");
                                sb.append(i);
                                sb.append("].Comment");
                                sb.append("\r\n");
                                sb.append(callbackData.getCoBrandingInfo().get(i).Comment);
                            }
                        }
                        if(callbackData.getBnplInfo() != null) {
                            sb.append("\r\n");
                            sb.append("\r\n");
                            sb.append("BnplInfo.Installment");
                            sb.append("\r\n");
                            sb.append(callbackData.getBnplInfo().getInstallment());
                            sb.append("\r\n");
                            sb.append("BnplInfo.ChooseSubPayment");
                            sb.append("\r\n");
                            sb.append(callbackData.getBnplInfo().getChooseSubPayment());
                            sb.append("\r\n");
                            sb.append("BnplInfo.BNPLTradeNo");
                            sb.append("\r\n");
                            sb.append(callbackData.getBnplInfo().getBNPLTradeNo());
                        }

                        AlertUtil.showAlertDialog(mActivity, "提醒您", sb.toString(), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        }, "確定");
                    } else {
                        StringBuffer sb = new StringBuffer();
                        sb.append(callbackData.getRtnCode());
                        sb.append("\r\n");
                        sb.append(callbackData.getRtnMsg());

                        AlertUtil.showAlertDialog(mActivity, "提醒您", sb.toString(), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        }, "確定");
                    }
                    break;
                case Fail:
                    AlertUtil.showAlertDialog(mActivity, "提醒您", "Fail Code=" + callbackData.getRtnCode() + ", Msg=" + callbackData.getRtnMsg(), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    }, "確定");
                    break;
                case Cancel:
                    AlertUtil.showAlertDialog(mActivity, "提醒您", "交易取消", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    }, "確定");
                    break;
                case Exit:
                    AlertUtil.showAlertDialog(mActivity, "提醒您", "離開", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    }, "確定");
                    break;
            }
        }
    });
}
````

</details>


- ### setTitleBarBackgroundColor

設定titlebar背景顏色功能
<details open>
<summary><b>Java</b></summary>

```java
PaymentkitManager.setTitleBarBackgroundColor(mActivity, mModel.titleBarBackgroundColor.get());
```

</details>


- ### setOrientation

設定設定畫面方向

<details open>
<summary><b>Java</b></summary>

```java
PaymentkitManager.setOrientation(mActivity, position);
```

</details>


- ### setAppIdentifier

設定SchemeUrl廠商自定義名稱

<details open>
<summary><b>Java</b></summary>

```java
PaymentkitManager.setAppIdentifier(this,"123");
```

</details>


- ### getPaymentResult

當付款方式為 TWQR 或是綠界 Pay 時，由此功能取得付款結果內容

<details open>
<summary><b>Java</b></summary>

```java
PaymentkitManager.getPaymentResult(
        this,
        uri.toString(),
        activityResultLauncher,
        this::createPaymentCallbackHandle
);
```

</details>


<details open>
<summary><b>Java</b></summary>

```java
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
```

</details>



#### callback 狀態

````
callback 包含以下狀態
* Fail：執行失敗
* Success：執行成功
* Cancel：取消
* Exit：離開
* Unknown：未知
````



## Contact

綠界科技 技術客服信箱：techsupport@ecpay.com.tw

## License

Copyright © 1996-2026 Green World FinTech Service Co., Ltd. All rights reserved. 
