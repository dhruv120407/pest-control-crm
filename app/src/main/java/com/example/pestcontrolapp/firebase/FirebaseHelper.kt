package com.example.pestcontrolapp.firebase

import android.util.Log
import com.example.pestcontrolapp.model.Customer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.Query

private const val TAG = "FirebaseHelper"
private const val CUSTOMERS_COLLECTION = "customers"

object FirebaseHelper {

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    val customersRef: com.google.firebase.firestore.CollectionReference
        get() = firestore.collection(CUSTOMERS_COLLECTION)

    init {
        // Enable offline persistence so records remain available without network.
        firestore.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
    }

    // -------------------- Authentication --------------------

    fun signUp(email: String, password: String, listener: AuthListener, fullName: String? = null) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val uid = user?.uid ?: ""
                    if (user != null && !fullName.isNullOrBlank()) {
                        val profileUpdate = UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName.trim())
                            .build()
                        user.updateProfile(profileUpdate)
                    }
                    Log.d(TAG, "Sign up success: $uid")
                    listener.onSuccess(uid)
                } else {
                    val msg = task.exception?.message ?: "Sign up failed"
                    Log.w(TAG, "Sign up error", task.exception)
                    listener.onError(msg)
                }
            }
    }

    fun signIn(email: String, password: String, listener: AuthListener) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: ""
                    Log.d(TAG, "Sign in success: $uid")
                    listener.onSuccess(uid)
                } else {
                    val msg = task.exception?.message ?: "Sign in failed"
                    Log.w(TAG, "Sign in error", task.exception)
                    listener.onError(msg)
                }
            }
    }

    fun signOut() {
        auth.signOut()
        Log.d(TAG, "Signed out")
    }

    fun currentUserId(): String? = auth.currentUser?.uid
    fun isLoggedIn(): Boolean = auth.currentUser != null

    // -------------------- Customer CRUD (Firestore) --------------------

    fun addCustomer(customer: Customer, listener: CustomerOperationListener) {
        val docRef = customersRef.document()
        val now = System.currentTimeMillis()
        val toSave = customer.copy(id = docRef.id, createdAt = now, updatedAt = now)
        docRef.set(toSave)
            .addOnSuccessListener { listener.onSuccess(toSave) }
            .addOnFailureListener { e ->
                Log.w(TAG, "Add customer failed", e)
                listener.onError(e.message ?: "Failed to add customer")
            }
    }

    fun getCustomer(id: String, listener: CustomerOperationListener) {
        if (id.isBlank()) {
            listener.onError("Invalid customer ID")
            return
        }
        customersRef.document(id).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val customer = doc.toObject(Customer::class.java)?.copy(id = doc.id)
                    if (customer != null) {
                        listener.onSuccess(customer)
                    } else {
                        listener.onError("Failed to parse customer record")
                    }
                } else {
                    listener.onError("Customer not found")
                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Get customer failed", e)
                listener.onError(e.message ?: "Failed to load customer")
            }
    }

    fun getAllCustomers(listener: CustomerListListener) {
        customersRef.orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<Customer>()
                for (doc in snapshot.documents) {
                    val c = doc.toObject(Customer::class.java)?.copy(id = doc.id)
                    if (c != null) {
                        list.add(c)
                    }
                }
                listener.onSuccess(list)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Load customers failed", e)
                listener.onError(e.message ?: "Failed to load customers")
            }
    }

    fun updateCustomer(customer: Customer, listener: CustomerOperationListener) {
        val id = customer.id
        if (id.isNullOrBlank()) {
            listener.onError("Invalid customer ID")
            return
        }
        val toSave = customer.copy(updatedAt = System.currentTimeMillis())
        customersRef.document(id).set(toSave)
            .addOnSuccessListener { listener.onSuccess(toSave) }
            .addOnFailureListener { e ->
                Log.w(TAG, "Update customer failed", e)
                listener.onError(e.message ?: "Update failed")
            }
    }

    fun deleteCustomer(id: String, listener: CustomerOperationListener) {
        if (id.isBlank()) {
            listener.onError("Invalid customer ID")
            return
        }
        customersRef.document(id).delete()
            .addOnSuccessListener { listener.onSuccess(null) }
            .addOnFailureListener { e ->
                Log.w(TAG, "Delete customer failed", e)
                listener.onError(e.message ?: "Delete failed")
            }
    }

    // -------------------- Listeners --------------------

    interface AuthListener {
        fun onSuccess(uid: String)
        fun onError(message: String)
    }

    interface CustomerOperationListener {
        fun onSuccess(customer: Customer?)
        fun onError(message: String)
    }

    interface CustomerListListener {
        fun onSuccess(list: List<Customer>)
        fun onError(message: String)
    }
}
