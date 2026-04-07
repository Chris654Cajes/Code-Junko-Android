// File: ui/FileAdapter.kt
package com.codejunko.editor.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.codejunko.editor.R
import com.codejunko.editor.data.model.CodeFile
import com.codejunko.editor.data.model.Language
import com.codejunko.editor.databinding.ItemFileBinding

/**
 * RecyclerView adapter for displaying code files in the file explorer.
 */
class FileAdapter(
    private val onItemClick: (CodeFile) -> Unit,
    private val onItemLongClick: (CodeFile) -> Unit
) : ListAdapter<CodeFile, FileAdapter.FileViewHolder>(FileDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ItemFileBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FileViewHolder(
        private val binding: ItemFileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
            binding.root.setOnLongClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemLongClick(getItem(position))
                }
                true
            }
        }

        fun bind(file: CodeFile) {
            binding.fileName.text = file.name
            binding.fileMeta.text = "${file.getFormattedSize()} • ${file.getFormattedDate()}"
            binding.languageBadge.text = file.language.displayName.uppercase()
            
            // Set icon tint based on language
            val iconTint = when (file.language) {
                Language.JAVA -> R.color.syntax_keyword
                Language.KOTLIN -> R.color.syntax_annotation
                Language.PYTHON -> R.color.syntax_string
                Language.JAVASCRIPT -> R.color.syntax_number
                Language.HTML -> R.color.syntax_keyword
                Language.CSS -> R.color.syntax_annotation
                Language.CPP -> R.color.syntax_number
                else -> R.color.text_secondary
            }
            binding.fileIcon.setImageResource(R.drawable.ic_file)
            binding.fileIcon.setColorTint(binding.root.context.getColor(iconTint))
        }
    }

    private fun android.widget.ImageView.setColorTint(color: Int) {
        setColorFilter(color)
    }

    /**
     * DiffUtil callback for efficient list updates
     */
    class FileDiffCallback : DiffUtil.ItemCallback<CodeFile>() {
        override fun areItemsTheSame(oldItem: CodeFile, newItem: CodeFile): Boolean {
            return oldItem.path == newItem.path
        }

        override fun areContentsTheSame(oldItem: CodeFile, newItem: CodeFile): Boolean {
            return oldItem == newItem
        }
    }
}