package com.example.firebase.presentation.chat

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

data class Message(val user: String = "", val text: String = "")

class ChatViewModel : ViewModel() {
    private val db = Firebase.database("https://soundconnect-ecc16-default-rtdb.europe-west1.firebasedatabase.app").getReference("messages")
    val messages = mutableStateListOf<Message>()

    init {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messages.clear()
                snapshot.children.forEach {
                    val msg = it.getValue(Message::class.java)
                    if (msg != null) messages.add(msg)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun sendMessage(user: String, text: String) {
        if (text.isNotBlank()) {
            db.push().setValue(Message(user, text))
        }
    }
}