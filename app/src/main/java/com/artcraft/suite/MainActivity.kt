package com.artcraft.suite

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var rootContainer: FrameLayout
    private lateinit var launcherScroll: ScrollView
    private var webView: WebView? = null
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private val FILE_CHOOSER_REQUEST = 1001

    private data class Studio(
        val id: String,
        val title: String,
        val subtitle: String,
        val accentHex: String
    )

    private val studios = listOf(
        Studio("photocraft", "PhotoCraft", "Chỉnh sửa ảnh chuyên nghiệp & Layer", "#3B82F6"),
        Studio("designcraft", "DesignCraft", "Thiết kế đồ họa & Bố cục", "#EC4899"),
        Studio("vectorcraft", "VectorCraft", "Vẽ Vector & Minh họa", "#F59E0B"),
        Studio("lightcraft", "LightCraft", "Chỉnh màu RAW & Ánh sáng", "#06B6D4"),
        Studio("effectcraft", "EffectCraft", "Hiệu ứng hình ảnh & Bộ lọc", "#8B5CF6"),
        Studio("filmcraft", "FilmCraft", "Dựng phim & Video Timeline", "#EF4444"),
        Studio("printcraft", "PrintCraft", "Xử lý PDF, OCR & In ấn", "#10B981")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0F172A")
        window.navigationBarColor = Color.parseColor("#0F172A")

        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        launcherScroll = buildLauncherView()
        rootContainer.addView(launcherScroll)
        setContentView(rootContainer)
    }

    private fun buildLauncherView(): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val header = TextView(this).apply {
            text = "ArtCraft Suite"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        val sub = TextView(this).apply {
            text = "7 Studio sáng tạo hợp nhất • Android 16 GPU"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 8, 0, 40)
        }
        col.addView(header)
        col.addView(sub)

        for (s in studios) {
            col.addView(buildStudioCard(s))
        }

        scroll.addView(col)
        return scroll
    }

    private fun buildStudioCard(studio: Studio): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(36, 32, 36, 32)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = 28f
                setStroke(2, Color.parseColor("#334155"))
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = 24
            layoutParams = lp
            setOnClickListener { openStudio(studio) }
        }

        val badge = TextView(this).apply {
            text = studio.title.take(2).uppercase()
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor(studio.accentHex))
                cornerRadius = 20f
            }
            layoutParams = LinearLayout.LayoutParams(108, 108).apply {
                rightMargin = 32
            }
        }

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val title = TextView(this).apply {
            text = studio.title
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        val desc = TextView(this).apply {
            text = studio.subtitle
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 0)
        }
        textCol.addView(title)
        textCol.addView(desc)

        card.addView(badge)
        card.addView(textCol)
        return card
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openStudio(studio: Studio) {
        val assetPath = "www/${studio.id}/index.html"
        val hasLocalBundle = try {
            assets.open(assetPath).close()
            true
        } catch (_: Exception) {
            false
        }

        val wv = WebView(this).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            webViewClient = WebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    this@MainActivity.filePathCallback?.onReceiveValue(null)
                    this@MainActivity.filePathCallback = filePathCallback
                    val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    startActivityForResult(Intent.createChooser(intent, "Chọn tệp"), FILE_CHOOSER_REQUEST)
                    return true
                }
            }
        }

        if (hasLocalBundle) {
            wv.loadUrl("file:///android_asset/$assetPath")
        } else {
            val html = """
                <!DOCTYPE html>
                <html><head><meta name="viewport" content="width=device-width,initial-scale=1">
                <style>
                  body{margin:0;background:#0f172a;color:#e2e8f0;font-family:sans-serif;display:flex;align-items:center;justify-content:center;min-height:100vh;padding:24px;box-sizing:border-box}
                  .box{max-width:420px;background:#1e293b;border:1px solid #334155;border-radius:16px;padding:24px}
                  h2{margin:0 0 8px;color:#fff} p{color:#94a3b8;line-height:1.5;font-size:14px}
                  code{background:#0f172a;padding:2px 6px;border-radius:6px;color:#38bdf8}
                </style></head>
                <body><div class="box">
                  <h2>${studio.title}</h2>
                  <p>Khung Android 16 GPU đã sẵn sàng.</p>
                  <p>Để kích hoạt lõi xử lý WASM ngoại tuyến, hãy chép bản build web vào <code>assets/www/${studio.id}/</code> hoặc chạy GitHub Actions trong repo dự án.</p>
                </div></body></html>
            """.trimIndent()
            wv.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
        }

        webView?.destroy()
        webView = wv
        launcherScroll.visibility = View.GONE
        rootContainer.addView(wv)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_REQUEST) {
            val res = if (resultCode == RESULT_OK && data?.data != null) arrayOf(data.data!!) else null
            filePathCallback?.onReceiveValue(res)
            filePathCallback = null
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val wv = webView
        if (wv != null) {
            if (wv.canGoBack()) {
                wv.goBack()
            } else {
                rootContainer.removeView(wv)
                wv.destroy()
                webView = null
                launcherScroll.visibility = View.VISIBLE
            }
        } else {
            super.onBackPressed()
        }
    }
}
