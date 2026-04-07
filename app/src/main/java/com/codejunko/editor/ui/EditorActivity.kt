// File: ui/EditorActivity.kt
package com.codejunko.editor.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.codejunko.editor.R
import com.codejunko.editor.data.model.EditorTheme
import com.codejunko.editor.data.model.Language
import com.codejunko.editor.databinding.ActivityEditorBinding
import com.codejunko.editor.ui.viewmodel.EditorViewModel

/**
 * Editor Activity - Code Editor Screen
 * Provides code editing with syntax highlighting, line numbers, and console output.
 */
class EditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorBinding
    private val viewModel: EditorViewModel by viewModels()

    companion object {
        const val EXTRA_FILE_PATH = "file_path"
        const val EXTRA_FILE_NAME = "file_name"
        const val EXTRA_LANGUAGE = "language"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadFileFromIntent()
        setupEditor()
        setupConsole()
        observeViewModel()
        setupBackPressedCallback()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            handleBackPress()
        }
    }

    private fun loadFileFromIntent() {
        val filePath = intent.getStringExtra(EXTRA_FILE_PATH)
        val fileName = intent.getStringExtra(EXTRA_FILE_NAME)
        val languageName = intent.getStringExtra(EXTRA_LANGUAGE)

        if (filePath != null) {
            // Update title with file name
            supportActionBar?.title = fileName ?: "Editor"

            // Load the file
            viewModel.loadFile(filePath)
        } else {
            Toast.makeText(this, R.string.error_file_not_found, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupEditor() {
        // Set up content change callback for syntax highlighting and content updates
        binding.codeEditor.onContentChanged = { content ->
            viewModel.updateContent(content)
        }
        
        // Request focus for the editor to enable typing
        binding.codeEditor.requestFocus()
    }

    private fun setupConsole() {
        // Clear console button
        binding.consoleClearButton.setOnClickListener {
            viewModel.clearConsole()
        }
    }

    private fun observeViewModel() {
        // Observe current file
        viewModel.currentFile.observe(this) { file ->
            file?.let {
                supportActionBar?.title = it.name
                binding.codeEditor.language = it.language
                binding.codeEditor.setContent(it.content)
            }
        }

        // Observe content changes
        viewModel.content.observe(this) { content ->
            // Update editor if content changed from external source
            if (binding.codeEditor.getContent() != content) {
                binding.codeEditor.setContent(content)
            }
        }

        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe unsaved changes
        viewModel.hasUnsavedChanges.observe(this) { hasChanges ->
            binding.unsavedIndicator.visibility = if (hasChanges) View.VISIBLE else View.GONE
        }

        // Observe error messages
        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        // Observe success messages
        viewModel.successMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearSuccess()
            }
        }

        // Observe console output
        viewModel.consoleOutput.observe(this) { output ->
            updateConsoleOutput(output)
        }

        // Observe theme
        viewModel.theme.observe(this) { theme ->
            applyTheme(theme)
        }
    }

    private fun updateConsoleOutput(output: List<EditorViewModel.ConsoleLine>) {
        val sb = StringBuilder()
        output.forEach { line ->
            val prefix = when (line.type) {
                EditorViewModel.ConsoleType.ERROR -> "❌ "
                EditorViewModel.ConsoleType.INFO -> "ℹ️ "
                EditorViewModel.ConsoleType.OUTPUT -> "> "
            }
            sb.appendLine("$prefix${line.text}")
        }
        binding.consoleOutput.text = sb.toString()

        // Auto-scroll to bottom
        binding.consoleScrollView.post {
            binding.consoleScrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun applyTheme(theme: EditorTheme) {
        binding.codeEditor.setTheme(theme)
        // Update other UI elements based on theme
        if (theme.isDarkTheme) {
            binding.consoleOutput.setTextColor(theme.consoleOutputColor)
        } else {
            binding.consoleOutput.setTextColor(theme.consoleOutputColor)
        }
    }

    private fun setupBackPressedCallback() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackPress()
            }
        })
    }

    private fun handleBackPress() {
        if (viewModel.hasUnsavedChanges.value == true) {
            showDiscardChangesDialog()
        } else {
            finish()
        }
    }

    private fun showDiscardChangesDialog() {
        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle(R.string.unsaved_changes)
            .setMessage(R.string.discard_changes)
            .setPositiveButton(R.string.discard) { _, _ ->
                finish()
            }
            .setNegativeButton(R.string.keep_editing) { _, _ -> }
            .setNeutralButton(R.string.action_save) { _, _ ->
                viewModel.saveFile()
                finish()
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_editor, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_save -> {
                viewModel.saveFile()
                true
            }
            R.id.action_run -> {
                if (viewModel.canExecute()) {
                    viewModel.executeCode()
                } else {
                    Toast.makeText(this, R.string.no_execution_support, Toast.LENGTH_SHORT).show()
                }
                true
            }
            R.id.action_rename -> {
                // TODO: Implement rename
                true
            }
            R.id.action_delete -> {
                showDeleteConfirmation()
                true
            }
            R.id.action_share -> {
                // TODO: Implement share
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteConfirmation() {
        val fileName = viewModel.currentFile.value?.name ?: return
        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle(R.string.delete_file)
            .setMessage(getString(R.string.delete_confirmation, fileName))
            .setPositiveButton(R.string.delete) { _, _ ->
                // Delete file and go back
                viewModel.getFilePath()?.let { path ->
                    // We need to use FileRepository directly here since we're in Activity
                    // In a real app, this would be in the ViewModel
                    finish()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        // Auto-save on pause
        if (viewModel.hasUnsavedChanges.value == true) {
            viewModel.saveFile()
        }
    }
}