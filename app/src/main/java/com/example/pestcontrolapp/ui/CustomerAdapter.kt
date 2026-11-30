package com.example.pestcontrolapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pestcontrolapp.R
import com.example.pestcontrolapp.databinding.ItemCustomerBinding
import com.example.pestcontrolapp.model.Customer
import com.example.pestcontrolapp.utils.FormatUtils

class CustomerAdapter(
    private val onCustomerClick: (Customer) -> Unit,
    private val onDeleteClick: (Customer) -> Unit
) : ListAdapter<Customer, CustomerAdapter.ViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Customer>() {
            override fun areItemsTheSame(oldItem: Customer, newItem: Customer): Boolean =
                oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Customer, newItem: Customer): Boolean =
                oldItem == newItem
        }
    }

    class ViewHolder(private val binding: ItemCustomerBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(customer: Customer, onClick: (Customer) -> Unit, onDelete: (Customer) -> Unit) {
            binding.tvName.text = customer.fullName
            binding.tvPhone.text = FormatUtils.formatPhone(customer.phone)
            binding.tvPestType.text = customer.pestType
            binding.statusChip.text = customer.status
            binding.tvDate.text = FormatUtils.formatServiceDate(customer.preferredDate)

            val statusColor = when (customer.status.lowercase()) {
                Customer.STATUS_COMPLETED.lowercase() -> R.color.status_completed
                Customer.STATUS_SCHEDULED.lowercase() -> R.color.status_scheduled
                Customer.STATUS_CANCELLED.lowercase() -> R.color.status_cancelled
                else -> R.color.status_pending
            }
            binding.statusChip.setChipBackgroundColorResource(statusColor)

            binding.root.setOnClickListener { onClick(customer) }
            binding.btnDelete.setOnClickListener { onDelete(customer) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCustomerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val customer = getItem(position)
        holder.bind(customer, onCustomerClick, onDeleteClick)
    }
}
