package com.multispace.app

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 16, 26)
    private val card = Color.rgb(30, 30, 46)
    private val purple = Color.rgb(167, 139, 250)
    private lateinit var body: LinearLayout
    private val launcher by lazy { getSystemService(LAUNCHER_APPS_SERVICE) as LauncherApps }
    private val dpm by lazy { getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager }
    private val admin by lazy { ComponentName(this, MultiSpaceAdminReceiver::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22.dp(), 28.dp(), 22.dp(), 24.dp())
        }
        scroll.addView(body)
        root.addView(scroll, ViewGroup.LayoutParams(-1, 0).also { it.height = 0 })
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            setBackgroundColor(card)
            gravity = Gravity.CENTER
        }
        nav.addView(button("HOME") { showHome() }, LinearLayout.LayoutParams(0, 52.dp(), 1f))
        nav.addView(button("APPS") { showApps() }, LinearLayout.LayoutParams(0, 52.dp(), 1f))
        nav.addView(button("SETTINGS") { showSettings() }, LinearLayout.LayoutParams(0, 52.dp(), 1f))
        root.addView(nav)
        setContentView(root)

        body.addView(text("MULTISPACE  /  ANDROID", 13f, purple, true))
        body.addView(text("One phone.\nSeparate app spaces.", 30f, Color.WHITE, true).pad(0, 12, 0, 8))
        body.addView(text("Keep personal and second accounts in separate Android profiles.", 14f, 0xFFADB4CC.toInt()).pad(0, 0, 0, 22))
        val profiles = runCatching { launcher.profiles }.getOrDefault(emptyList())
        val workExists = profiles.size > 1
        body.addView(panel(if (workExists) "WORK PROFILE DETECTED" else "GET STARTED",
            if (workExists) "A separate Android profile is available on this device." else "Create an Android work profile to install a second copy of supported apps."))
        body.addView(button(if (workExists) "OPEN APPS IN PROFILES" else "SET UP SECOND SPACE") {
            if (workExists) showApps() else provisionProfile()
        }.pad(0, 16, 0, 0))
        body.addView(text("How it works", 19f, Color.WHITE, true).pad(0, 26, 0, 8))
        body.addView(panel("1  Create profile", "Android creates an isolated work profile if your device supports it."))
        body.addView(panel("2  Install apps again", "Open Play Store inside the work profile and install the apps you want there."))
        body.addView(panel("3  Keep accounts separate", "Each profile has its own app data and sign-in."))
        body.addView(text("MultiSpace does not copy APKs or bypass app security. Device and manufacturer support varies.", 12f, 0xFFADB4CC.toInt()).pad(0, 18, 0, 8))
    }

    private fun showApps() {
        showShell("YOUR APPS", "Apps installed in each Android profile")
        val profiles = runCatching { launcher.profiles }.getOrDefault(emptyList())
        if (profiles.isEmpty()) {
            body.addView(panel("No profiles found", "Set up a work profile first."))
            body.addView(button("SET UP PROFILE") { provisionProfile() })
            return
        }
        profiles.forEachIndexed { index, user ->
            val label = if (index == 0) "PERSONAL PROFILE" else "SECOND SPACE / WORK PROFILE"
            body.addView(text(label, 13f, purple, true).pad(0, 18, 0, 8))
            val apps = runCatching { launcher.getActivityList(null, user) }.getOrDefault(emptyList())
            if (apps.isEmpty()) body.addView(panel("No launchable apps", "Install apps in this profile first."))
            apps.sortedBy { it.label.toString().lowercase() }.forEach { info ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(12.dp(), 9.dp(), 8.dp(), 9.dp())
                    setBackgroundColor(card)
                }
                val name = TextView(this).apply {
                    text = info.label
                    textSize = 15f
                    setTextColor(Color.WHITE)
                }
                row.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(Button(this).apply {
                    text = "OPEN"
                    setOnClickListener {
                        runCatching { launcher.startMainActivity(info.componentName, user, null, null) }
                            .onFailure { Toast.makeText(this@MainActivity, "Could not open this app in that profile.", Toast.LENGTH_SHORT).show() }
                    }
                })
                body.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 6.dp() })
            }
        }
        body.addView(button("REFRESH") { showApps() }.pad(0, 14, 0, 0))
    }

    private fun showSettings() {
        showShell("SETTINGS", "Manage your MultiSpace setup")
        body.addView(button("OPEN ANDROID WORK PROFILE SETTINGS") {
            try { startActivity(Intent(Settings.ACTION_MANAGED_PROFILE_SETTINGS)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        })
        body.addView(button("APP NOTIFICATION SETTINGS") {
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        }.pad(0, 10, 0, 0))
        body.addView(panel("Privacy", "MultiSpace does not collect account passwords or message content. Android manages profile isolation and app data."))
        body.addView(text("Version 1.0.0  •  Minimum Android 9 (API 28)", 12f, 0xFFADB4CC.toInt()).pad(0, 18, 0, 0))
    }

    private fun provisionProfile() {
        if (dpm.isProfileOwnerApp(packageName)) {
            toast("MultiSpace already manages this profile.")
            return
        }
        if (!packageManager.hasSystemFeature("android.software.managed_users")) {
            toast("This device does not report managed-profile support.")
            return
        }
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
            putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, admin)
            putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, true)
        }
        try { startActivityForResult(intent, 100) }
        catch (_: Exception) { toast("Android or the phone manufacturer does not allow work-profile setup here.") }
    }

    @Deprecated("Deprecated by Android; retained for Android 9 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            toast(if (resultCode == RESULT_OK) "Profile setup finished. Check Apps." else "Profile setup was cancelled or unavailable.")
            showHome()
        }
    }

    private fun showShell(title: String, subtitle: String) {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22.dp(), 26.dp(), 22.dp(), 24.dp()) }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { setBackgroundColor(card) }
        nav.addView(button("HOME") { showHome() }, LinearLayout.LayoutParams(0, 52.dp(), 1f))
        nav.addView(button("APPS") { showApps() }, LinearLayout.LayoutParams(0, 52.dp(), 1f))
        nav.addView(button("SETTINGS") { showSettings() }, LinearLayout.LayoutParams(0, 52.dp(), 1f))
        root.addView(nav)
        setContentView(root)
        body.addView(text(title, 13f, purple, true))
        body.addView(text(subtitle, 24f, Color.WHITE, true).pad(0, 8, 0, 12))
    }

    private fun panel(title: String, description: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16.dp(), 15.dp(), 16.dp(), 15.dp())
        setBackgroundColor(card)
        addView(text(title, 15f, Color.WHITE, true))
        addView(text(description, 13f, 0xFFADB4CC.toInt()).pad(0, 6, 0, 0))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9.dp() }
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(91, 67, 155))
        setOnClickListener { action() }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun TextView.pad(l: Int, t: Int, r: Int, b: Int) = apply { setPadding(l.dp(), t.dp(), r.dp(), b.dp()) }
    private fun Int.dp() = (this * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
