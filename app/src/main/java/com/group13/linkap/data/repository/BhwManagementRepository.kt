package com.group13.linkap.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.group13.linkap.data.model.UserProfile

class BhwManagementRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    fun getBhwProfiles(
        barangayId: String,
        onResult: (Result<List<UserProfile>>) -> Unit
    ) {
        if (barangayId.isBlank()) {
            onResult(Result.success(emptyList()))
            return
        }

        firestore.collection("users")
            .whereEqualTo("barangayId", barangayId)
            .whereEqualTo("role", "BHW")
            .get()
            .addOnSuccessListener { snapshot ->
                val profiles = snapshot.documents.map { doc ->
                    UserProfile(
                        uid = doc.id,
                        fullName = doc.getString("fullName").orEmpty(),
                        email = doc.getString("email").orEmpty(),
                        role = doc.getString("role") ?: "BHW",
                        barangayId = doc.getString("barangayId").orEmpty(),
                        isActive = doc.getBoolean("isActive") ?: false
                    )
                }.sortedBy { it.fullName }

                onResult(Result.success(profiles))
            }
            .addOnFailureListener { exception ->
                onResult(Result.failure(exception))
            }
    }

    fun updateBhwStatus(
        uid: String,
        isActive: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        if (uid.isBlank()) {
            onResult(Result.failure(Exception("Invalid user ID")))
            return
        }

        firestore.collection("users")
            .document(uid)
            .update("isActive", isActive)
            .addOnSuccessListener {
                onResult(Result.success(Unit))
            }
            .addOnFailureListener { exception ->
                onResult(Result.failure(exception))
            }
    }
}
