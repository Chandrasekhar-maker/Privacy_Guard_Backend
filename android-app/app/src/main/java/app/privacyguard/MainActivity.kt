package app.privacyguard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var whatsapp: CheckBox
    private lateinit var instagram: CheckBox
    private lateinit var disclosure: CheckBox
    private lateinit var openSettings: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(ChatCurtainService.PREFS, MODE_PRIVATE)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
        }
        page.addView(TextView(this).apply {
            text = "Privacy Guard"
            textSize = 28f
        })
        page.addView(TextView(this).apply {
            text = "A vigorous shake shows a full-screen privacy curtain while a selected app appears to be in a chat. Shake again or tap the curtain to reveal the screen."
            textSize = 16f
            setPadding(0, 20, 0, 20)
        })

        whatsapp = CheckBox(this).apply {
            text = "Enable for WhatsApp"
            isChecked = prefs.getBoolean(ChatCurtainService.WHATSAPP_ENABLED, false)
        }
        instagram = CheckBox(this).apply {
            text = "Enable for Instagram"
            isChecked = prefs.getBoolean(ChatCurtainService.INSTAGRAM_ENABLED, false)
        }
        page.addView(whatsapp)
        page.addView(instagram)
        page.addView(TextView(this).apply {
            text = "Accessibility disclosure\n\nIf enabled, Android sends Privacy Guard app window-change events so it can detect when you leave a selected app and remove the curtain. Privacy Guard checks view structure only inside the selected apps to estimate whether a chat is open. It does not read message text, contact names, or screenshots, and does not transmit screen information. Detection is approximate and may miss chats or mistake another screen for a chat. A vigorous shake shows a full-screen curtain. You can turn off the service at any time in Android Settings."
            textSize = 14f
            setPadding(0, 20, 0, 20)
        })
        page.addView(Button(this).apply {
            text = "Save selected apps"
            setOnClickListener {
                prefs.edit()
                    .putBoolean(ChatCurtainService.WHATSAPP_ENABLED, whatsapp.isChecked)
                    .putBoolean(ChatCurtainService.INSTAGRAM_ENABLED, instagram.isChecked)
                    .apply()
            }
        })
        disclosure = CheckBox(this).apply {
            text = "I understand and agree to enable this screen-structure based feature"
            isChecked = prefs.getBoolean(ChatCurtainService.DISCLOSURE_ACCEPTED, false)
        }
        page.addView(disclosure)
        openSettings = Button(this).apply {
            text = "Open Accessibility Settings"
            isEnabled = disclosure.isChecked
            setOnClickListener {
                if (disclosure.isChecked) startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        disclosure.setOnCheckedChangeListener { _, checked ->
            openSettings.isEnabled = checked
            prefs.edit().putBoolean(ChatCurtainService.DISCLOSURE_ACCEPTED, checked).apply()
        }
        page.addView(openSettings)
        page.addView(TextView(this).apply {
            text = "In Accessibility Settings, enable “Privacy Guard chat curtain”. No account or backend setup is needed."
            textSize = 14f
            setPadding(0, 16, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(page) })
    }

    override fun onPause() {
        super.onPause()
        if (::whatsapp.isInitialized) {
            getSharedPreferences(ChatCurtainService.PREFS, MODE_PRIVATE).edit()
                .putBoolean(ChatCurtainService.WHATSAPP_ENABLED, whatsapp.isChecked)
                .putBoolean(ChatCurtainService.INSTAGRAM_ENABLED, instagram.isChecked)
                .putBoolean(ChatCurtainService.DISCLOSURE_ACCEPTED, disclosure.isChecked)
                .apply()
        }
    }
}
