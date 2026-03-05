package com.alarmapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class AlarmAdapter(
    private val onEdit: (Alarm) -> Unit,
    private val onToggle: (Alarm, Boolean) -> Unit,
    private val onDelete: (Alarm) -> Unit
) : ListAdapter<Alarm, AlarmAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvLabel: TextView = itemView.findViewById(R.id.tvLabel)
        val tvRepeat: TextView = itemView.findViewById(R.id.tvRepeat)
        val switchEnabled: Switch = itemView.findViewById(R.id.switchEnabled)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alarm, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val alarm = getItem(position)

        if (alarm.isTimer) {
            val h = alarm.timerSeconds / 3600
            val m = (alarm.timerSeconds % 3600) / 60
            val s = alarm.timerSeconds % 60
            holder.tvTime.text = if (h > 0) {
                String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s)
            } else {
                String.format(Locale.getDefault(), "%02d:%02d", m, s)
            }
        } else {
            holder.tvTime.text = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute)
        }

        holder.tvLabel.text = alarm.label.ifEmpty { if (alarm.isTimer) "タイマー" else "アラーム" }

        holder.tvRepeat.text = when (alarm.repeatType) {
            RepeatType.NONE -> "1回のみ"
            RepeatType.DAILY -> "毎日"
            RepeatType.WEEKLY -> {
                val days = listOf("日", "月", "火", "水", "木", "金", "土")
                alarm.repeatDays.sorted().joinToString("・") { days[it] } + " 毎週"
            }
            RepeatType.MONTHLY -> "毎月${alarm.repeatMonthDay}日"
        }

        holder.switchEnabled.isChecked = alarm.isEnabled
        holder.switchEnabled.setOnCheckedChangeListener(null)
        holder.switchEnabled.setOnCheckedChangeListener { _, checked ->
            onToggle(alarm, checked)
        }

        holder.itemView.setOnClickListener { onEdit(alarm) }
        holder.btnDelete.setOnClickListener { onDelete(alarm) }
    }

    class DiffCallback : DiffUtil.ItemCallback<Alarm>() {
        override fun areItemsTheSame(oldItem: Alarm, newItem: Alarm) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Alarm, newItem: Alarm) = oldItem == newItem
    }
}
