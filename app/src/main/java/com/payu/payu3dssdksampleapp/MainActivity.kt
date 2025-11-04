package com.payu.payu3dssdksampleapp

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.textfield.TextInputEditText
import com.payu.paymentparamhelper.PaymentParams
import com.payu.paymentparamhelper.PayuConstants.POST_SALT
import com.payu.threeDS2.PayU3DS2
import com.payu.threeDS2.config.ACSContentConfig
import com.payu.threeDS2.config.PayU3DS2Config
import com.payu.threedsbase.config.PayU3DS22MFAResponse
import com.payu.threedsbase.data.PayU3DS2DeviceWarning
import com.payu.threedsbase.interfaces.listeners.PayU3DS2Callback
import com.payu.threedsbase.interfaces.listeners.PayUHashGeneratedListener
import com.payu.threedsui.interfaces.listeners.PayU3DS2PaymentCallback
import com.payu.threedsui.uiCustomisation.BottomSheetCustomisation
import com.payu.threedsui.uiCustomisation.ButtonCustomisation
import com.payu.threedsui.uiCustomisation.FontFamilyCustomisation
import com.payu.threedsui.uiCustomisation.LabelCustomisation
import com.payu.threedsui.uiCustomisation.TextBoxCustomisation
import com.payu.threedsui.uiCustomisation.ToolbarCustomisation
import com.payu.threedsui.uiCustomisation.UICustomisation
import com.payu.threedsui.uiCustomisation.enums.FontName
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import java.util.Date


class MainActivity : AppCompatActivity(), PayU3DS2PaymentCallback, PayU3DS2Callback {

    private val et_card_token by lazy { findViewById<TextInputEditText>(R.id.et_card_token) }
    private val et_key by lazy { findViewById<TextInputEditText>(R.id.et_key) }
    private val et_pg by lazy { findViewById<TextInputEditText>(R.id.et_pg) }
    private val et_bankCode by lazy { findViewById<TextInputEditText>(R.id.et_bankCode) }
    private val et_salt by lazy { findViewById<TextInputEditText>(R.id.et_salt) }
    private val et_txn_amount by lazy { findViewById<TextInputEditText>(R.id.et_txn_amount) }
    private val et_txn_id by lazy { findViewById<TextInputEditText>(R.id.et_txn_id) }

    // Layout views
    private val layout_bs_customisation by lazy { findViewById<View>(R.id.layout_bs_customisation) }
    private val layout_button_customisation by lazy { findViewById<View>(R.id.layout_button_customisation) }
    private val layout_custom_ui by lazy { findViewById<View>(R.id.layout_custom_ui) }
    private val layout_label_customisation by lazy { findViewById<View>(R.id.layout_label_customisation) }
    private val layout_textBox_customisation by lazy { findViewById<View>(R.id.layout_textBox_customisation) }
    private val layout_toolbar_customisation by lazy { findViewById<View>(R.id.layout_toolbar_customisation) }

    // Switch views
    private val scAuthOnly by lazy { findViewById<SwitchCompat>(R.id.scAuthOnly) }
    private val scAutoRead by lazy { findViewById<SwitchCompat>(R.id.scAutoRead) }
    private val scAutoSubmit by lazy { findViewById<SwitchCompat>(R.id.scAutoSubmit) }
    private val scHashTimeout by lazy { findViewById<SwitchCompat>(R.id.scHashTimeout) }
    private val scSaveCard by lazy { findViewById<SwitchCompat>(R.id.scSaveCard) }
    private val scTridentityTheme by lazy { findViewById<SwitchCompat>(R.id.scTridentityTheme) }
    private val switch_acs_on_off by lazy { findViewById<SwitchCompat>(R.id.switch_acs_on_off) }
    private val switch_bs_on_off by lazy { findViewById<SwitchCompat>(R.id.switch_bs_on_off) }
    private val switch_btn_on_off by lazy { findViewById<SwitchCompat>(R.id.switch_btn_on_off) }
    private val switch_label_on_off by lazy { findViewById<SwitchCompat>(R.id.switch_label_on_off) }
    private val switch_textBox_on_off by lazy { findViewById<SwitchCompat>(R.id.switch_textBox_on_off) }
    private val switch_toolbar_on_off by lazy { findViewById<SwitchCompat>(R.id.switch_toolbar_on_off) }

    // Customization views - Bottom Sheet
    private val tv_bs_bgColor by lazy { findViewById<TextView>(R.id.tv_bs_bgColor) }
    private val tv_bs_cornerRadius by lazy { findViewById<TextView>(R.id.tv_bs_cornerRadius) }
    private val tv_bs_font_color by lazy { findViewById<TextView>(R.id.tv_bs_font_color) }
    private val tv_bs_font_size by lazy { findViewById<TextView>(R.id.tv_bs_font_size) }
    private val tv_bs_header_font_size by lazy { findViewById<TextView>(R.id.tv_bs_header_font_size) }
    private val tv_bs_label_font_size by lazy { findViewById<TextView>(R.id.tv_bs_label_font_size) }
    private val tv_bs_resend_text_color by lazy { findViewById<TextView>(R.id.tv_bs_resend_text_color) }

    // Customization views - Button
    private val tv_btn_bgColor by lazy { findViewById<TextView>(R.id.tv_btn_bgColor) }
    private val tv_btn_cornerRadius by lazy { findViewById<TextView>(R.id.tv_btn_cornerRadius) }
    private val tv_btn_font_size by lazy { findViewById<TextView>(R.id.tv_btn_font_size) }
    private val tv_btn_resend_text_color by lazy { findViewById<TextView>(R.id.tv_btn_resend_text_color) }
    private val tv_btn_text_color by lazy { findViewById<TextView>(R.id.tv_btn_text_color) }

    // Customization views - Custom UI
    private val scCustomUI by lazy { findViewById<SwitchCompat>(R.id.scCustomUI) }
    private val scShowTimer by lazy { findViewById<SwitchCompat>(R.id.scShowTimer) }
    private val tv_amount by lazy { findViewById<TextView>(R.id.tv_amount) }
    private val tv_merchant_name by lazy { findViewById<TextView>(R.id.tv_merchant_name) }
    private val tv_otp_content by lazy { findViewById<TextView>(R.id.tv_otp_content) }
    private val tv_resend_btn_title by lazy { findViewById<TextView>(R.id.tv_resend_btn_title) }
    private val tv_resend_max_otp_content by lazy { findViewById<TextView>(R.id.tv_resend_max_otp_content) }
    private val tv_resend_otp_content by lazy { findViewById<TextView>(R.id.tv_resend_otp_content) }
    private val tv_submit_btn_title by lazy { findViewById<TextView>(R.id.tv_submit_btn_title) }

    // Customization views - Label
    private val acs_label_font_name_value by lazy { findViewById<Spinner>(R.id.acs_label_font_name_value) }
    private val acs_label_heading_name_value by lazy { findViewById<Spinner>(R.id.acs_label_heading_name_value) }
    private val tv_headingFontSize by lazy { findViewById<TextView>(R.id.tv_headingFontSize) }
    private val tv_labelFontSize by lazy { findViewById<TextView>(R.id.tv_labelFontSize) }
    private val tv_labelHeadingTextColor by lazy { findViewById<TextView>(R.id.tv_labelHeadingTextColor) }
    private val tv_labelTextColor by lazy { findViewById<TextView>(R.id.tv_labelTextColor) }

    // Textbox customization views
    private val acs_font_name_value by lazy { findViewById<Spinner>(R.id.acs_font_name_value) }
    private val tv_borderColor by lazy { findViewById<TextView>(R.id.tv_borderColor) }
    private val tv_borderWidth by lazy { findViewById<TextView>(R.id.tv_borderWidth) }
    private val tv_cornerRadius by lazy { findViewById<TextView>(R.id.tv_cornerRadius) }
    private val tv_fontSize by lazy { findViewById<TextView>(R.id.tv_fontSize) }
    private val tv_textColor by lazy { findViewById<TextView>(R.id.tv_textColor) }

    // Toolbar customization views
    private val acs_toolbar_font_name_value by lazy { findViewById<Spinner>(R.id.acs_toolbar_font_name_value) }
    private val tv_bgColor by lazy { findViewById<TextView>(R.id.tv_bgColor) }
    private val tv_buttonText by lazy { findViewById<TextView>(R.id.tv_buttonText) }
    private val tv_headingText by lazy { findViewById<TextView>(R.id.tv_headingText) }
    private val tv_toolbarFontSize by lazy { findViewById<TextView>(R.id.tv_toolbarFontSize) }
    private val tv_toolbarTextColor by lazy { findViewById<TextView>(R.id.tv_toolbarTextColor) }

    // Constants
    private val HASH_NAME = "hashName"
    private val HASH_STRING = "hashString"
    private val CP_LOOKUP_API_HASH = "lookup_api_hash";

    private var scFallback: SwitchCompat? = null
    private var scEnv: SwitchCompat? = null

    // UAT Testing
    private val key = ""
    private var salt = ""
    private var fontName = arrayOf(
        "Nothing", FontName.ROBOTO_MEDIUM.name, FontName.ROBOTO_REGULAR.name
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        scFallback = findViewById(R.id.scFallback)
        scEnv = findViewById(R.id.scEnv)
        initCustomisationView()
        et_key?.setText(key)
        et_salt?.setText(salt)

        val fontNameAdapter: ArrayAdapter<*> = ArrayAdapter<Any?>(
            this, android.R.layout.simple_spinner_item, fontName
        )

        fontNameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        acs_font_name_value.adapter = fontNameAdapter
        acs_toolbar_font_name_value.adapter = fontNameAdapter
        acs_label_font_name_value.adapter = fontNameAdapter
        acs_label_heading_name_value.adapter = fontNameAdapter


        findViewById<AppCompatButton>(R.id.btn_makePayment).setOnClickListener {
            val config = PayU3DS2Config()
            val paymentParams = createPaymentParams()
            config.fallback3DS1 = scFallback!!.isChecked
            config.isProduction = scEnv!!.isChecked
            config.autoRead = scAutoRead.isChecked
            config.autoSubmit = scAutoSubmit.isChecked
            config.authenticateOnly = scAuthOnly.isChecked
            config.enableCustomizedOtpUIFlow = scCustomUI.isChecked
            config.enableTxnTimeoutTimer = scShowTimer.isChecked
            config.merchantName = tv_merchant_name.text.toString()
            config.amount = tv_amount.text.toString()
            config.enableMFAViaBiometric = true
            val acsContentConfig = ACSContentConfig()
            acsContentConfig.otpContent = tv_otp_content.text.toString()
            acsContentConfig.resendButtonTitle = tv_resend_btn_title.text.toString()
            acsContentConfig.submitButtonTitle = tv_submit_btn_title.text.toString()
            acsContentConfig.resendInfoContent = tv_resend_otp_content.text.toString()
            acsContentConfig.maxResendInfoContent = tv_resend_max_otp_content.text.toString()
            config.acsContentConfig = acsContentConfig
            setCustomisation(config, (scTridentityTheme!!.isChecked));
            initialisePayment(config, paymentParams)
        }
    }

    private fun setCustomisation(config: PayU3DS2Config, isThemeEnabled : Boolean = false) {
        if(isThemeEnabled) {
            val textBoxCustomisation =
                createTextBoxCustomisation()

            val buttonCustomisation =
                createButtonCustomisation()

            val toolbarCustomisation =
                createToolbarCustomisation()
         //   var fontFamilyCustomisation = createFontCustomisation();

            val labelCustomisation = createLabelCustomisation()

            val bottomSheetCustomisation = createBottomSheetCustomisation()

            val uiCustomisation =
                UICustomisation.Builder()
                    .setButtonCustomisation(buttonCustomisation.build())
                    .setToolbarCustomisation(toolbarCustomisation.build())
                    .setLabelCustomisation(labelCustomisation.build())
                    .setTextBoxCustomisation(textBoxCustomisation.build())
                    .setBottomSheetCustomisation(bottomSheetCustomisation.build())
               //     .setFontFamilyCustomisation(fontFamilyCustomisation.build())

            config.uiCustomisation = uiCustomisation.build()
            config.setDefaultProgressLoader(true, "#33CCCC")
        }
    }

    private fun createBottomSheetCustomisation(): BottomSheetCustomisation.Builder {
        val bottomSheetCustomisation = BottomSheetCustomisation.Builder()
            .setButtonBackgroundColor(tv_bs_bgColor.text.toString())
        if (!tv_bs_cornerRadius.text.toString()
                .isNullOrEmpty()
        ) bottomSheetCustomisation.setCornerRadius(tv_bs_cornerRadius.text.toString().toInt())

        if (!tv_bs_font_color.text.toString()
                .isNullOrEmpty()
        ) bottomSheetCustomisation.setTextFontColor(tv_bs_font_color.text.toString())
        if (!tv_bs_resend_text_color.text.toString()
                .isNullOrEmpty()
        ) bottomSheetCustomisation.setResendTextFontColor(tv_bs_resend_text_color.text.toString())
        if (!tv_bs_font_size.text.toString()
                .isNullOrEmpty()
        ) bottomSheetCustomisation.setTextFontSize(tv_bs_font_size.text.toString().toInt())

        if (!tv_bs_label_font_size.text.toString()
                .isNullOrEmpty()
        ) bottomSheetCustomisation.setLabelTextFontSize(
            tv_bs_label_font_size.text.toString().toInt()
        )

        if (!tv_bs_header_font_size.text.toString()
                .isNullOrEmpty()
        ) bottomSheetCustomisation.setHeadingTextFontSize(
            tv_bs_header_font_size.text.toString().toInt()
        )
        return bottomSheetCustomisation
    }

    private fun createLabelCustomisation(): LabelCustomisation.Builder {
        val labelCustomisation = LabelCustomisation.Builder()
            .setHeadingTextColor(tv_labelHeadingTextColor.text.toString())
            .setTextColor(tv_labelTextColor.text.toString())

        if (acs_label_font_name_value.selectedItem != null && !acs_label_font_name_value.selectedItem.toString()
                .equals("Nothing", ignoreCase = true)
        ) labelCustomisation.setTextFontName(FontName.valueOf(acs_label_font_name_value.selectedItem.toString()))

        if (acs_label_heading_name_value.selectedItem != null && !acs_label_heading_name_value.selectedItem.toString()
                .equals("Nothing", ignoreCase = true)
        ) labelCustomisation.setHeadingTextFontName(FontName.ROBOTO_REGULAR)



        if (!tv_labelFontSize.text.toString().isNullOrEmpty()) labelCustomisation.setTextFontSize(
            tv_labelFontSize.text.toString().toInt()
        )
        if (!tv_headingFontSize.text.toString()
                .isNullOrEmpty()
        ) labelCustomisation.setHeadingTextFontSize(tv_headingFontSize.text.toString().toInt())
        return labelCustomisation
    }

    private fun createToolbarCustomisation(): ToolbarCustomisation.Builder {
        val toolbarCustomisation =
            ToolbarCustomisation.Builder().setBackgroundColor(tv_bgColor.text.toString())
                .setButtonText(tv_buttonText.text.toString())
                .setHeaderText(tv_headingText.text.toString())
                .setTextColor(tv_toolbarTextColor.text.toString())

        if (acs_toolbar_font_name_value.selectedItem != null && !acs_toolbar_font_name_value.selectedItem.toString()
                .equals("Nothing", ignoreCase = true)
        ) toolbarCustomisation.setTextFontName(FontName.valueOf(acs_toolbar_font_name_value.selectedItem.toString()))


        if (!tv_toolbarFontSize.text.toString()
                .isNullOrEmpty()
        ) toolbarCustomisation.setTextFontSize(tv_toolbarFontSize.text.toString().toInt())
        return toolbarCustomisation
    }

    private fun createButtonCustomisation(): ButtonCustomisation.Builder {
        val buttonCustomisation =
            ButtonCustomisation.Builder().setBackgroundColor(tv_btn_bgColor.text.toString())
        if (!tv_btn_cornerRadius.text.toString()
                .isNullOrEmpty()
        ) buttonCustomisation.setCornerRadius(tv_btn_cornerRadius.text.toString().toInt())

        if (!tv_btn_resend_text_color.text.toString()
                .isNullOrEmpty()
        ) buttonCustomisation.setResendTextFontColor(tv_btn_resend_text_color.text.toString())
        if (!tv_btn_text_color.text.toString()
                .isNullOrEmpty()
        ) buttonCustomisation.setTextFontColor(tv_btn_text_color.text.toString())
        if (!tv_btn_font_size.text.toString().isNullOrEmpty()) buttonCustomisation.setTextFontSize(
            tv_btn_font_size.text.toString().toInt()
        )
        return buttonCustomisation
    }

    private fun createTextBoxCustomisation(): TextBoxCustomisation.Builder {
        val textBoxCustomisation =
            TextBoxCustomisation.Builder().setTextColor(tv_textColor.text.toString())
                .setBorderColor(tv_borderColor.text.toString())

        if (!tv_cornerRadius.text.toString().isNullOrEmpty()) textBoxCustomisation.setCornerRadius(
            tv_cornerRadius.text.toString().toInt()
        )
        if (!tv_fontSize.text.toString().isNullOrEmpty()) textBoxCustomisation.setTextFontSize(
            tv_fontSize.text.toString().toInt()
        )
        if (!tv_borderWidth.text.toString().isNullOrEmpty()) textBoxCustomisation.setBorderWidth(
            tv_borderWidth.text.toString().toInt()
        )

        if (acs_font_name_value.selectedItem != null && !acs_font_name_value.selectedItem.toString()
                .equals("Nothing", ignoreCase = true)
        ) textBoxCustomisation.setTextFontName(FontName.valueOf(acs_font_name_value.selectedItem.toString()))
        return textBoxCustomisation
    }


    private fun createFontCustomisation(): FontFamilyCustomisation.Builder {
        val fontFamilyCustomisation =
            FontFamilyCustomisation.Builder()
                .setHeaderFontFamily("fonts/android400header.ttf")
                .setSubTextFontFamily("fonts/rubikbubblessub.ttf")
        return fontFamilyCustomisation
    }

    private fun initCustomisationView() {
        switch_textBox_on_off.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layout_textBox_customisation.visibility = View.VISIBLE
            } else {
                layout_textBox_customisation.visibility = View.GONE
            }
        }

        switch_toolbar_on_off.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layout_toolbar_customisation.visibility = View.VISIBLE
            } else {
                layout_toolbar_customisation.visibility = View.GONE
            }
        }
        switch_btn_on_off.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layout_button_customisation.visibility = View.VISIBLE
            } else {
                layout_button_customisation.visibility = View.GONE
            }
        }

        switch_label_on_off.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layout_label_customisation.visibility = View.VISIBLE
            } else {
                layout_label_customisation.visibility = View.GONE
            }
        }
        switch_bs_on_off.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layout_bs_customisation.visibility = View.VISIBLE
            } else {
                layout_bs_customisation.visibility = View.GONE
            }
        }

        switch_acs_on_off.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layout_custom_ui.visibility = View.VISIBLE
            } else {
                layout_custom_ui.visibility = View.GONE
            }
        }
    }

    private fun initialisePayment(
        config: PayU3DS2Config, paymentParams: PaymentParams
    ) {
        PayU3DS2.initiatePayment(this, config, paymentParams, this)
    }

    private fun createPaymentParams(): PaymentParams {
        val paymentParams = PaymentParams()
        paymentParams.cardNumber =
            findViewById<TextInputEditText>(R.id.et_card_number).text.toString()
        paymentParams.key = et_key.text.toString()
        paymentParams.cvv = findViewById<TextInputEditText>(R.id.et_card_cvv).text.toString()
        paymentParams.expiryMonth =
            findViewById<TextInputEditText>(R.id.et_card_expiry_month).text.toString()
        paymentParams.expiryYear =
            findViewById<TextInputEditText>(R.id.et_card_expiry_year).text.toString()
        paymentParams.firstName = ""
        paymentParams.txnId = Date().time.toString()
        et_txn_id.setText(paymentParams.txnId)
        paymentParams.amount = et_txn_amount.text.toString()
        paymentParams.productInfo = "Product Info"
        paymentParams.email = ""
        paymentParams.udf1 = "test"
        paymentParams.udf2 = "testing"
        paymentParams.udf3 = "test1"
        paymentParams.udf4 = "test2"
        paymentParams.udf5 = "test3"
        paymentParams.surl = ""
        paymentParams.storeCard = if (scSaveCard!!.isChecked) 1 else 0
        paymentParams.userCredentials = ""
        paymentParams.cardToken = et_card_token.text.toString()
        paymentParams.furl = ""

        paymentParams.partnerWebhookSuccess = findViewById<TextInputEditText>(R.id.et_partner_webhook_success).text.toString()
        paymentParams.partnerWebhookFailure = findViewById<TextInputEditText>(R.id.et_partner_webhook_failure).text.toString()

        if (!et_bankCode.text.toString().isEmpty()) {
            paymentParams.bankCode = et_bankCode.text.toString().uppercase()
        }

        if (!et_pg.text.toString().isEmpty()) {
            paymentParams.pg = et_pg.text.toString().uppercase()
        }

        return paymentParams
    }

    private var paymentResponse: Any? = null

    private fun processResponseAuthorizeAPI(response: Any) {
        val res = getThreeDSPaymentResponse(response)
        res?.let {
            showResponseDialog(it)
        }
    }

    private fun getThreeDSPaymentResponse(response: Any): Any? {
        return response
    }

    private fun showResponseDialog(response: Any) {
        runOnUiThread {
            val builder =
                AlertDialog.Builder(this, androidx.appcompat.R.style.Theme_AppCompat_Light_Dialog_Alert)
            builder.setCancelable(true)
            builder.setMessage(response.toString())
            builder.setPositiveButton(
                "Ok"
            ) { _, _ -> // Do something
                builder.create().dismiss()
            }

            val dialog = builder.create()
            dialog.show()

            dialog.getButton(DialogInterface.BUTTON_POSITIVE)
                .setTextColor(resources.getColor(R.color.black))
        }

    }

    override fun onPaymentSuccess(successResponse: Any) {
        processResponseAuthorizeAPI(successResponse)
    }

    override fun onPaymentFailure(failureResponse: Any) {
        processResponseAuthorizeAPI(failureResponse)
    }


    override fun onPaymentCancel(isTxnInitiated: Boolean) {
        Toast.makeText(
            this@MainActivity, "Transaction cancelled by user", Toast.LENGTH_LONG
        ).show()
    }

    override fun onError(errorCode: Int, errorMessage: String) {
        Toast.makeText(this@MainActivity, "onError"+errorMessage, Toast.LENGTH_LONG).show()
    }

    override fun generateHash(
        map: HashMap<String, String>, hashGenerationListener: PayUHashGeneratedListener
    ) {
        Thread {
            if (scHashTimeout.isChecked) Thread.sleep(12000)
            Log.d("TAG","HASH_STRING " +map[HASH_STRING]+" HASH_NAME "+
                    map[HASH_NAME] +" POST_SALT "+ map[POST_SALT])
            if (map.containsKey(HASH_STRING) && map.containsKey(HASH_NAME)) {
                val hashData = map[HASH_STRING]
                val hashName = map[HASH_NAME]
                val postSalt = map[POST_SALT]
                val hash: String?
                var newsalt = et_salt.text.toString()

                if (!postSalt.isNullOrEmpty()) {
                    newsalt += postSalt
                }
                if (hashName.equals("pricingHash")) {
                    newsalt = "<your salt>"
                }
                if (hashName.equals(
                        CP_LOOKUP_API_HASH, ignoreCase = true
                    )
                ) {
                    hash = HashGenerationUtils.generateHashFromSDK(
                        hashData!!, newsalt, "<merchant secret key>"
                    )
                } else {
                    hash = HashGenerationUtils.generateHashFromSDK(
                        hashData!!, newsalt
                    )
                }

                if (!TextUtils.isEmpty(hash)) {
                    val hashMap: HashMap<String, String> = HashMap()
                    hashMap[hashName!!] = hash!!
                    runOnUiThread({
                        hashGenerationListener.onHashGenerated(hashMap)

                    })
                }
            }


        }.start()


    }


    override fun mfaRegistrationStatus(response: PayU3DS22MFAResponse?) {

        val statusMsg = response?.type?.name + " "+ response?.status?.name
        this@MainActivity.runOnUiThread {
            this@MainActivity.runOnUiThread {
                Toast.makeText(
                    this, "Registration Status: $statusMsg", Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onSuccess(response: Any) {
        Toast.makeText(
            this,  (response as List<PayU3DS2DeviceWarning>).get(0).message, Toast.LENGTH_LONG
        ).show()
    }
}