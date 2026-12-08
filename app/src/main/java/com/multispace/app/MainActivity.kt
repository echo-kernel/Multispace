package com.multispace.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 12, 20)
    private val surface = Color.rgb(23, 27, 41)
    private val surface2 = Color.rgb(31, 36, 53)
    private val accent = Color.rgb(139, 116, 255)
    private val muted = Color.rgb(157, 166, 190)
    private lateinit var content: LinearLayout
    private var tab = 0
    private var search = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20.dp, 24.dp, 20.dp, 24.dp) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { setBackgroundColor(surface); gravity = Gravity.CENTER }
        nav.addView(navButton("APPS", 0), LinearLayout.LayoutParams(0, 58.dp, 1f))
        nav.addView(navButton("MY SPACE", 1), LinearLayout.LayoutParams(0, 58.dp, 1f))
        nav.addView(navButton("ABOUT", 2), LinearLayout.LayoutParams(0, 58.dp, 1f))
        root.addView(nav)
        setContentView(root)
        when (tab) { 0 -> appsPage(); 1 -> spacePage(); else -> aboutPage() }
    }

    private fun appsPage() {
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        brand.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_multispace_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(42.dp, 42.dp))
        brand.addView(label("MULTISPACE", 14f, accent, true).apply { setPadding(10.dp, 0, 0, 0) })
        content.addView(brand)
        content.addView(label("Your apps,\nseparate spaces.", 30f, Color.WHITE, true).apply { setPadding(0, 10.dp, 0, 8.dp) })
        content.addView(label("Choose an installed app to prepare it for a private second space.", 14f, muted))
        val input = EditText(this).apply {
            hint = "Search installed apps"
            setHintTextColor(muted)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            setPadding(14.dp, 8.dp, 14.dp, 8.dp)
            setBackgroundColor(surface)
            setText(search)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { search = s?.toString().orEmpty(); showAppRows() }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        content.addView(input, LinearLayout.LayoutParams(-1, 50.dp).apply { topMargin = 20.dp; bottomMargin = 12.dp })
        content.addView(label("INSTALLED APPLICATIONS", 12f, accent, true))
        appRows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(appRows)
        showAppRows()
    }

    private lateinit var appRows: LinearLayout

    private fun showAppRows() {
        if (!::appRows.isInitialized) return
        appRows.removeAllViews()
        val apps = packageManager.getInstalledApplications(0)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .filter { packageManager.getApplicationLabel(it).toString().contains(search, true) }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        if (apps.isEmpty()) {
            appRows.addView(panel("No apps found", "Try a different search."))
            return
        }
        apps.forEach { info -> appRows.addView(appRow(info)) }
    }

    private fun appRow(info: ApplicationInfo): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12.dp, 10.dp, 10.dp, 10.dp)
            setBackgroundColor(surface)
        }
        val icon = ImageView(this).apply {
            setImageDrawable(packageManager.getApplicationIcon(info))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        row.addView(icon, LinearLayout.LayoutParams(42.dp, 42.dp))
        val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12.dp, 0, 6.dp, 0) }
        details.addView(label(packageManager.getApplicationLabel(info).toString(), 15f, Color.WHITE, true))
        details.addView(label(info.packageName, 10f, muted))
        row.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply {
            text = "ADD"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(14.dp, 9.dp, 14.dp, 9.dp)
            setBackgroundColor(accent)
            setOnClickListener { showRuntimeNotice() }
        })
        row.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 7.dp }
        return row
    }

    private fun spacePage() {
        content.addView(label("MY SPACE", 13f, accent, true))
        content.addView(label("Your second space", 28f, Color.WHITE, true).apply { setPadding(0, 10.dp, 0, 8.dp) })
        content.addView(panel("Virtualization engine not connected", "This build has the new MultiSpace interface, but it cannot yet run a second instance of another app. Apps added here must not be presented as cloned until the container runtime is integrated and tested."))
        content.addView(label("No cloned apps yet", 15f, Color.WHITE, true).apply { setPadding(0, 22.dp, 0, 6.dp) })
        content.addView(label("When the runtime is ready, your isolated app instances will appear here.", 13f, muted))
    }

    private fun aboutPage() {
        content.addView(label("ABOUT MULTISPACE", 13f, accent, true))
        content.addView(label("Private by design.", 28f, Color.WHITE, true).apply { setPadding(0, 10.dp, 0, 10.dp) })
        content.addView(panel("No ads", "MultiSpace is designed without advertising, subscriptions, or account sign-in."))
        content.addView(panel("Android 9+", "Minimum supported version: Android 9 (API 28)."))
        content.addView(panel("Honest status", "The installed-app browser is implemented. The app virtualization runtime, isolated app data, and in-container launching are still pending."))
        content.addView(label("MultiSpace • 0.2.0 • Development build", 12f, muted).apply { setPadding(0, 18.dp, 0, 0) })
    }

    private fun showRuntimeNotice() {
        Toast.makeText(this, "App virtualization runtime is not integrated yet. No clone has been created.", Toast.LENGTH_LONG).show()
        tab = 1
        render()
    }

    private fun navButton(text: String, index: Int) = TextView(this).apply {
        this.text = text
        gravity = Gravity.CENTER
        textSize = 12f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (tab == index) accent else muted)
        setOnClickListener { tab = index; render() }
    }

    private fun panel(title: String, description: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16.dp, 15.dp, 16.dp, 15.dp)
        setBackgroundColor(surface2)
        addView(label(title, 15f, Color.WHITE, true))
        addView(label(description, 13f, muted).apply { setPadding(0, 6.dp, 0, 0) })
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10.dp }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private val Int.dp: Int get() = (this * resources.displayMetrics.density).toInt()
}
