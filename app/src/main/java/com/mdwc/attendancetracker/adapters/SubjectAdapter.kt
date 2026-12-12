package com.mdwc.attendancetracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getColor
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mdwc.attendancetracker.R
import com.mdwc.attendancetracker.databinding.SubjectsCardBinding
import com.mdwc.attendancetracker.helpers.SummaryStatus
import com.mdwc.attendancetracker.helpers.colorRes
import com.mdwc.attendancetracker.helpers.percentText
import com.mdwc.attendancetracker.helpers.subjectColorRes
import com.mdwc.attendancetracker.helpers.summarize
import com.mdwc.attendancetracker.models.SubjectWithStats
import kotlin.math.roundToInt


class SubjectAdapter(
    private val onClick: (SubjectWithStats) -> Unit,
    private val onLongClick: (SubjectWithStats, View) -> Unit
) : ListAdapter<SubjectWithStats, SubjectAdapter.VH>(DIFF) {

    class VH(val binding: SubjectsCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = SubjectsCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.root.clipToOutline = true
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            subName.text = item.name
            val s = summarize(item.attended, item.total, item.target)

            colorStripe.setBackgroundColor(getColor(root.context, subjectColorRes(item.colorIndex)))
            percentage.text = s.percentText()
            percentageCircle.progress = s.percent ?: 0f
            percentageCircle.progressBarColor =
                getColor(root.context, s.status.colorRes())
            subTarget.text = when (s.status) {
                SummaryStatus.NO_DATA -> "No lectures yet · Target ${s.target}%"
                else -> "${s.attended}/${s.total} · Target ${s.target}%"
            }
            root.setOnClickListener { onClick(item) }

            root.setOnLongClickListener { v ->
                onLongClick(item, v)
                true
            }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<SubjectWithStats>() {
            override fun areItemsTheSame(a: SubjectWithStats, b: SubjectWithStats) = a.id == b.id
            override fun areContentsTheSame(a: SubjectWithStats, b: SubjectWithStats) = a == b
        }
    }
}