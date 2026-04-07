// File: ui/SettingsActivity.kt
package com.codejunko.editor.ui

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.codejunko.editor.R
import com.codejunko.editor.databinding.ActivitySettingsBinding
import com.codejunko.editor.ui.viewmodel.SettingsViewModel

/**
 * Settings Activity - Theme and Editor Customization
 * Allows users to customize theme colors, font sizes, and editor preferences.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupUI()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupUI() {
        // Theme mode spinner
        binding.themeModeSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                viewModel.updateThemeMode(position)
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        // Background color picker
        binding.bgColorPicker.setOnClickListener {
            showColorPicker(viewModel.getCurrentTheme().backgroundColor) { color ->
                viewModel.updateBackgroundColor(color)
            }
        }

        // Text color picker
        binding.textColorPicker.setOnClickListener {
            showColorPicker(viewModel.getCurrentTheme().textColor) { color ->
                viewModel.updateTextColor(color)
            }
        }

        // Font size controls
        binding.fontSizeDecrease.setOnClickListener {
            val current = viewModel.fontSize.value ?: 14f
            viewModel.updateFontSize(current - 1f)
        }

        binding.fontSizeIncrease.setOnClickListener {
            val current = viewModel.fontSize.value ?: 14f
            viewModel.updateFontSize(current + 1f)
        }

        // Tab size spinner
        binding.tabSizeSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val sizes = resources.getIntArray(R.array.tab_size_values)
                if (position < sizes.size) {
                    viewModel.updateTabSize(sizes[position])
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        // Toggle switches
        binding.showLineNumbersToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleShowLineNumbers(isChecked)
        }

        binding.highlightCurrentLineToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleHighlightCurrentLine(isChecked)
        }

        // Syntax color pickers
        binding.keywordColorPicker.setOnClickListener {
            showColorPicker(viewModel.getCurrentTheme().keywordColor) { color ->
                viewModel.updateKeywordColor(color)
            }
        }

        binding.stringColorPicker.setOnClickListener {
            showColorPicker(viewModel.getCurrentTheme().stringColor) { color ->
                viewModel.updateStringColor(color)
            }
        }

        binding.commentColorPicker.setOnClickListener {
            showColorPicker(viewModel.getCurrentTheme().commentColor) { color ->
                viewModel.updateCommentColor(color)
            }
        }

        // Save button
        binding.saveButton.setOnClickListener {
            viewModel.saveSettings()
        }

        // Reset button
        binding.resetButton.setOnClickListener {
            showResetConfirmation()
        }
    }

    private fun observeViewModel() {
        // Observe theme changes for color previews
        viewModel.theme.observe(this) { theme ->
            binding.bgColorPreview.setBackgroundColor(theme.backgroundColor)
            binding.textColorPreview.setBackgroundColor(theme.textColor)
            binding.keywordColorPreview.setBackgroundColor(theme.keywordColor)
            binding.stringColorPreview.setBackgroundColor(theme.stringColor)
            binding.commentColorPreview.setBackgroundColor(theme.commentColor)
        }

        // Observe font size
        viewModel.fontSize.observe(this) { size ->
            binding.fontSizeValue.text = size.toInt().toString()
        }

        // Observe success messages
        viewModel.successMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearSuccess()
            }
        }

        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.saveButton.isEnabled = !isLoading
            binding.resetButton.isEnabled = !isLoading
        }
    }

    private fun showColorPicker(initialColor: Int, onColorSelected: (Int) -> Unit) {
        // Simple color picker using predefined colors
        val colors = listOf(
            Color.parseColor("#1E1E1E"), // Dark background
            Color.parseColor("#FFFFFF"), // White
            Color.parseColor("#569CD6"), // Blue (keywords)
            Color.parseColor("#CE9178"), // Orange (strings)
            Color.parseColor("#6A9955"), // Green (comments)
            Color.parseColor("#B5CEA8"), // Light green (numbers)
            Color.parseColor("#DCDCAA"), // Yellow (functions)
            Color.parseColor("#C586C0"), // Purple (annotations)
            Color.parseColor("#4EC9B0"), // Cyan (types)
            Color.parseColor("#F44336"), // Red
            Color.parseColor("#FF9800"), // Orange
            Color.parseColor("#FFEB3B"), // Yellow
            Color.parseColor("#4CAF50"), // Green
            Color.parseColor("#2196F3"), // Blue
            Color.parseColor("#9C27B0"), // Purple
            Color.parseColor("#795548")  // Brown
        )

        val colorNames = colors.map { "#" + Integer.toHexString(it).uppercase() }.toTypedArray()
        val checkedItem = colors.indexOf(initialColor).takeIf { it >= 0 } ?: 0

        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle("Select Color")
            .setSingleChoiceItems(colorNames, checkedItem) { dialog, which ->
                onColorSelected(colors[which])
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showResetConfirmation() {
        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle("Reset to Default")
            .setMessage("Are you sure you want to reset all settings to default?")
            .setPositiveButton("Reset") { _, _ ->
                viewModel.resetToDefault()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}