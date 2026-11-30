package com.example.pestcontrolapp.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pestcontrolapp.R
import com.example.pestcontrolapp.databinding.ActivityCustomerDashboardBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.model.Customer

class CustomerDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDashboardBinding
    private lateinit var adapter: CustomerAdapter
    private var allCustomers: List<Customer> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Pest Control Customers"

        adapter = CustomerAdapter(
            onCustomerClick = { customer ->
                val intent = Intent(this@CustomerDashboardActivity, CustomerDetailActivity::class.java)
                intent.putExtra("customer", customer)
                startActivity(intent)
            },
            onDeleteClick = { customer ->
                showDeleteConfirm(customer)
            }
        )

        binding.recyclerCustomers.layoutManager = LinearLayoutManager(this)
        binding.recyclerCustomers.adapter = adapter

        binding.btnAddCustomer.setOnClickListener {
            startActivity(Intent(this, RegisterCustomerActivity::class.java))
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCustomers(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadCustomers()
    }

    override fun onResume() {
        super.onResume()
        loadCustomers()
    }

    private fun loadCustomers() {
        binding.progressList.visibility = android.view.View.VISIBLE
        binding.tvEmpty.visibility = android.view.View.GONE

        FirebaseHelper.getAllCustomers(object : FirebaseHelper.CustomerListListener {
            override fun onSuccess(list: List<Customer>) {
                binding.progressList.visibility = android.view.View.GONE
                allCustomers = list
                filterCustomers(binding.etSearch.text.toString().trim())
            }

            override fun onError(message: String) {
                binding.progressList.visibility = android.view.View.GONE
                binding.tvEmpty.visibility = android.view.View.VISIBLE
                binding.tvEmpty.text = "Unable to load customers: $message"
                Toast.makeText(this@CustomerDashboardActivity, message, Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun filterCustomers(query: String) {
        val filtered = if (query.isBlank()) {
            allCustomers
        } else {
            val q = query.lowercase()
            allCustomers.filter { c ->
                c.fullName.lowercase().contains(q) ||
                    c.phone.contains(q) ||
                    c.email.lowercase().contains(q) ||
                    c.city.lowercase().contains(q) ||
                    c.pestType.lowercase().contains(q)
            }
        }
        adapter.submitList(filtered)

        binding.tvEmpty.visibility = if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        binding.tvEmpty.text = if (query.isBlank()) "No customers yet. Add your first customer!" else "No matching customers found."
    }

    private fun showDeleteConfirm(customer: Customer) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Customer")
            .setMessage("Are you sure you want to delete ${customer.fullName}? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                binding.progressList.visibility = android.view.View.VISIBLE
                FirebaseHelper.deleteCustomer(customer.id!!, object : FirebaseHelper.CustomerOperationListener {
                    override fun onSuccess(customer: Customer?) {
                        binding.progressList.visibility = android.view.View.GONE
                        loadCustomers()
                        Toast.makeText(this@CustomerDashboardActivity, "Customer deleted", Toast.LENGTH_SHORT).show()
                    }
                    override fun onError(message: String) {
                        binding.progressList.visibility = android.view.View.GONE
                        Toast.makeText(this@CustomerDashboardActivity, "Delete failed: $message", Toast.LENGTH_LONG).show()
                    }
                })
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                FirebaseHelper.signOut()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
