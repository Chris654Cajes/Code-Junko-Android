// File: ui/MainActivity.kt
package com.codejunko.editor.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codejunko.editor.R
import com.codejunko.editor.data.model.CodeFile
import com.codejunko.editor.data.model.Language
import com.codejunko.editor.databinding.ActivityMainBinding
import com.codejunko.editor.ui.viewmodel.MainViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * Main Activity - File Explorer
 * Displays list of code files and handles file creation, opening, and deletion.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var fileAdapter: FileAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    private fun setupRecyclerView() {
        fileAdapter = FileAdapter(
            onItemClick = { file -> openFile(file) },
            onItemLongClick = { file -> showFileContextMenu(file) }
        )
        binding.fileRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = fileAdapter
        }
    }

    private fun setupFab() {
        binding.fabNewFile.setOnClickListener {
            showNewFileDialog()
        }
    }

    private fun observeViewModel() {
        // Observe file list
        viewModel.files.observe(this) { files ->
            fileAdapter.submitList(files)
            updateEmptyState(files.isEmpty())
        }

        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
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

        // Observe navigation events
        viewModel.navigateToEditor.observe(this) { file ->
            file?.let {
                openEditor(it)
                viewModel.onNavigateToEditorComplete()
            }
        }

        // Observe file stats
        viewModel.fileStats.observe(this) { stats ->
            // Could update a status bar or similar
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.fileRecyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun openFile(file: CodeFile) {
        viewModel.openFile(file)
    }

    private fun openEditor(file: CodeFile) {
        val intent = Intent(this, EditorActivity::class.java).apply {
            putExtra(EditorActivity.EXTRA_FILE_PATH, file.path)
            putExtra(EditorActivity.EXTRA_FILE_NAME, file.name)
            putExtra(EditorActivity.EXTRA_LANGUAGE, file.language.name)
        }
        startActivity(intent)
    }

    private fun showNewFileDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_new_file, null)
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.fileNameInput)
        val languageSpinner = dialogView.findViewById<androidx.appcompat.widget.AppCompatSpinner>(R.id.languageSpinner)

        // Setup language spinner
        val languages = viewModel.getSupportedLanguages()
        val languageNames = languages.map { it.displayName }.toTypedArray()
        val adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            languageNames
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        languageSpinner.adapter = adapter

        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle(R.string.new_file)
            .setView(dialogView)
            .setPositiveButton(R.string.create) { _, _ ->
                val fileName = nameInput.text.toString().trim()
                val selectedLanguage = languages[languageSpinner.selectedItemPosition]
                
                if (fileName.isNotEmpty()) {
                    viewModel.createFile(fileName, selectedLanguage)
                } else {
                    Toast.makeText(this, R.string.invalid_file_name, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showFileContextMenu(file: CodeFile) {
        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle(file.name)
            .setItems(R.array.file_context_menu) { _, which ->
                when (which) {
                    0 -> openFile(file) // Open
                    1 -> showRenameDialog(file) // Rename
                    2 -> showDeleteConfirmation(file) // Delete
                }
            }
            .show()
    }

    private fun showRenameDialog(file: CodeFile) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_rename, null)
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.newNameInput)
        nameInput.setText(file.name)

        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle(R.string.rename_file)
            .setView(dialogView)
            .setPositiveButton(R.string.rename) { _, _ ->
                val newName = nameInput.text.toString().trim()
                if (newName.isNotEmpty() && newName != file.name) {
                    viewModel.renameFile(file, newName)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showDeleteConfirmation(file: CodeFile) {
        AlertDialog.Builder(this, R.style.Theme_CodeJunko_Dialog)
            .setTitle(R.string.delete_file)
            .setMessage(getString(R.string.delete_confirmation, file.name))
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteFile(file)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_refresh -> {
                viewModel.loadFiles()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadFiles()
    }
}