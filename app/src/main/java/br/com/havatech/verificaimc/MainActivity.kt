package br.com.havatech.verificaimc

import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var editHeight: EditText
    private lateinit var editWeight: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var txtSituation: TextView
    private lateinit var txtImcValue: TextView
    private lateinit var txtImcCategories: TextView
    private lateinit var txtImcRanges: TextView
    private lateinit var btnContainerTheme: LinearLayout
    private lateinit var btnToggleTheme: ImageButton
    private lateinit var txtThemeMode: TextView
    private var isDarkMode = false
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        // Forçando o modo claro como padrão
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnContainerTheme = findViewById(R.id.btnContainerTheme)
        btnToggleTheme = findViewById(R.id.btnThemeMode)
        txtThemeMode = findViewById(R.id.txtThemeMode)

        editHeight = findViewById(R.id.edit_imc_height)
        editWeight = findViewById(R.id.edit_imc_weight)
        progressBar = findViewById(R.id.progressBar)
        txtSituation = findViewById(R.id.txtSituation)
        txtImcValue = findViewById(R.id.txtImcValue)
        txtImcCategories = findViewById(R.id.txtImcCategories)
        txtImcRanges = findViewById(R.id.txtImcRanges)

        preferences = getSharedPreferences("app_prefs", MODE_PRIVATE)

        isDarkMode = preferences.getBoolean("dark_mode", false)

        val savedHeight = preferences.getString("height", "")
        val savedWeight = preferences.getString("weight", "")

        editHeight.setText(savedHeight)
        editWeight.setText(savedWeight)

        if (!savedHeight.isNullOrEmpty() && !savedWeight.isNullOrEmpty()) {
            updateProgress()
        }

        txtImcCategories.text = getCategoriesImc()
        txtImcRanges.text = getImcRanges()

        progressBar.max = 40

        toggleTheme(isDarkMode)

        btnContainerTheme.setOnClickListener {
            isDarkMode = !isDarkMode
            toggleTheme(isDarkMode)
            preferences.edit().putBoolean("dark_mode", isDarkMode).apply()
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateProgress()

                preferences.edit()
                    .putString("height", editHeight.text.toString())
                    .putString("weight", editWeight.text.toString())
                    .apply()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        editHeight.addTextChangedListener(textWatcher)
        editWeight.addTextChangedListener(textWatcher)

    }//Fim do método onCreate


    private fun toggleTheme(darkMode: Boolean) {
        val rootLayout = findViewById<LinearLayout>(R.id.main)

        if (darkMode) {
            rootLayout.setBackgroundColor(Color.parseColor("#84b295"))
            btnToggleTheme.setImageResource(R.drawable.dark_mode_24px)
            btnToggleTheme.setColorFilter(Color.parseColor("#12122b"))
            txtThemeMode.text = getString(R.string.dark_mode)
            txtThemeMode.setTextColor(Color.WHITE)

        } else {
            rootLayout.setBackgroundColor(Color.parseColor("#f0ddaa"))
            btnToggleTheme.setImageResource(R.drawable.light_mode_24px)
            btnToggleTheme.setColorFilter(Color.parseColor("#fea50d"))
            txtThemeMode.text = getString(R.string.light_mode)
            txtThemeMode.setTextColor(Color.BLACK)
        }
    }

    private fun updateProgress() {
        val heightStr = editHeight.text.toString()
        val weightStr = editWeight.text.toString()

        if (heightStr.isNotEmpty() && weightStr.isNotEmpty()) {
            val height = heightStr.toDoubleOrNull()
            val weight = weightStr.toDoubleOrNull()

            if (height != null && weight != null && height > 0) {
                val heightMeters = height / 100
                val imc = weight / (heightMeters * heightMeters)

                progressBar.progress = imc.toInt().coerceAtMost(progressBar.max)

                // Atualiza a cor da barra e o texto de resultado
                updateColorAndTextProgressBar(imc)
            }
        } else {
            progressBar.progress = 0
            txtSituation.text = ""
            txtImcValue.text = ""
        }
    }

    private fun updateColorAndTextProgressBar(imc: Double) {
        val (colorHex, textRes) = when {
            imc < 15 -> "#41CCBA" to R.string.imc_severely_low_weight
            imc < 16 -> "#7E57C2" to R.string.imc_very_low_weight
            imc < 18.5 -> "#64B5F6" to R.string.imc_low_weight
            imc < 25 -> "#81C784" to R.string.normal
            imc < 30 -> "#FFF176" to R.string.imc_high_weight
            imc < 35 -> "#FFB74D" to R.string.imc_so_high_weight
            imc < 40 -> "#E57373" to R.string.imc_severely_high_weight
            else -> "#D32F2F" to R.string.imc_extreme_weight
        }

        progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor(colorHex))
        txtSituation.setText(textRes)
        txtImcValue.text = getString(R.string.imc_response, imc)
    }

    private fun getCategoriesImc(): String {
        return buildString {
            appendLine("Tabela de Referência do IMC:")
            appendLine()
            appendLine(getString(R.string.imc_severely_low_weight))
            appendLine(getString(R.string.imc_very_low_weight))
            appendLine(getString(R.string.imc_low_weight))
            appendLine(getString(R.string.normal))
            appendLine(getString(R.string.imc_high_weight))
            appendLine(getString(R.string.imc_so_high_weight))
            appendLine(getString(R.string.imc_severely_high_weight))
            appendLine(getString(R.string.imc_extreme_weight))
        }
    }

    private fun getImcRanges(): String {
        return buildString {
            appendLine()
            appendLine()
            appendLine("< 15")
            appendLine("< 16")
            appendLine("< 18.5")
            appendLine("< 25")
            appendLine("< 30")
            appendLine("< 35")
            appendLine("< 40")
            appendLine(">= 40")
        }
    }


}