package com.example.taskfin.ui

import android.content.res.ColorStateList
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.taskfin.R
import com.example.taskfin.data.local.Task
import com.example.taskfin.data.local.TaskStatus
import com.example.taskfin.data.local.daysLeft
import com.example.taskfin.data.local.progress
import com.example.taskfin.data.local.setCardAccent
import com.example.taskfin.data.local.status
import com.example.taskfin.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.Locale

class TaskAdapter(
    private val onEdit: (Task) -> Unit,
    private val onToggleDone: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DIFF) {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        val item = holder.binding
        val status = task.status()
        val days = task.daysLeft()

        val accent: Int
        val badgeBg: Int
        val badgeFg: Int
        val badgeText: String
        val badgeIcon: Int
        when (status) {
            TaskStatus.SEGERA -> {
                accent = 0xFFBA1A1A.toInt(); badgeBg = 0xFFFFDAD6.toInt(); badgeFg = 0xFFBA1A1A.toInt()
                badgeText = "SEGERA"; badgeIcon = R.drawable.ic_task_bolt
            }
            TaskStatus.MENDATANG -> {
                accent = 0xFF3525CD.toInt(); badgeBg = 0xFF5B4FE9.toInt(); badgeFg = 0xFFE2DFFF.toInt()
                badgeText = "MENDATANG"; badgeIcon = R.drawable.ic_task_clock
            }
            TaskStatus.SELESAI -> {
                accent = 0xFF1E824C.toInt(); badgeBg = 0xFF92F7C9.toInt(); badgeFg = 0xFF006C49.toInt()
                badgeText = "SELESAI"; badgeIcon = R.drawable.ic_task_check
            }
        }

        item.root.setCardAccent(accent)
        ViewCompat.setBackgroundTintList(item.layoutBadge, ColorStateList.valueOf(badgeBg))
        item.imgBadge.setImageResource(badgeIcon)
        item.imgBadge.imageTintList = ColorStateList.valueOf(badgeFg)
        item.tvBadge.text = badgeText
        item.tvBadge.setTextColor(badgeFg)

        item.tvTitle.text = task.title
        item.tvSubtitle.text = listOf(task.subject, task.category)
            .filter { it.isNotBlank() }.joinToString(" • ")

        item.tvTitle.paintFlags = if (status == TaskStatus.SELESAI) {
            item.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            item.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        item.tvTitle.setTextColor(if (status == TaskStatus.SELESAI) 0xFF6B7280.toInt() else 0xFF1B1B24.toInt())

        item.tvStatusLabel.text = when {
            task.done -> "SUBMITTED"
            days < 0 -> "TERLAMBAT"
            days == 0 -> "HARI INI"
            days == 1 -> "BESOK"
            else -> "$days HARI LAGI"
        }
        item.tvStatusLabel.setTextColor(accent)
        item.tvDate.text =
            if (!task.done && days == 0) "23:59 WIB" else dateFormat.format(task.deadline)

        item.progress.isVisible = status != TaskStatus.SELESAI
        val progress = task.progress()
        item.progress.progress = progress
        val barColor = when {
            status == TaskStatus.SEGERA -> 0xFFBA1A1A.toInt()
            progress >= 30 -> 0xFF3525CD.toInt()
            else -> 0xFFC7C4F8.toInt()
        }
        item.progress.progressTintList = ColorStateList.valueOf(barColor)

        bindDoneButton(item, task, accent)

        item.btnEdit.setOnClickListener { onEdit(task) }
    }

    private fun bindDoneButton(item: ItemTaskBinding, task: Task, accent: Int) {
        val name = task.category.ifBlank { "Tugas" }
        val fg = if (task.done) 0xFF6B7280.toInt() else accent
        val bg = when {
            task.done -> 0xFFE5E7EB.toInt()
            accent == 0xFFBA1A1A.toInt() -> 0xFFFFDAD6.toInt()
            else -> 0xFFE2DFFF.toInt()
        }
        item.btnDone.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f * item.root.resources.displayMetrics.density
            setColor(bg)
        }
        item.tvDone.text = if (task.done) "Batalkan selesai" else "$name selesai"
        item.tvDone.setTextColor(fg)
        item.imgDone.imageTintList = ColorStateList.valueOf(fg)
        item.btnDone.setOnClickListener { onToggleDone(task) }
    }

    fun taskAt(position: Int): Task = getItem(position)

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
        }
    }
}