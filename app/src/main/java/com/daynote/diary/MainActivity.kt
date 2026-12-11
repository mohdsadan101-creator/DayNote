package com.daynote.diary

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    private lateinit var etDiaryNote: EditText
    private lateinit var btnSaveNote: Button
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        etDiaryNote = findViewById(R.id.etDiaryNote)
        btnSaveNote = findViewById(R.id.btnSaveNote)
        btnLogout = findViewById(R.id.btnLogout)

        // Har user ka apna node Firebase Realtime Database mein
        dbRef = FirebaseDatabase.getInstance()
            .getReference("users")
            .child(currentUser.uid)
            .child("latest_note")

        loadSavedNote()

        btnSaveNote.setOnClickListener {
            val noteText = etDiaryNote.text.toString().trim()
            if (noteText.isEmpty()) {
                Toast.makeText(this, "Kuch note toh likho pehle", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSaveNote.isEnabled = false
            dbRef.setValue(noteText)
                .addOnSuccessListener {
                    btnSaveNote.isEnabled = true
                    Toast.makeText(this, "Note save ho gaya!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    btnSaveNote.isEnabled = true
                    Toast.makeText(this, "Save nahi ho paya: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadSavedNote() {
        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val savedNote = snapshot.getValue(String::class.java)
                if (!savedNote.isNullOrEmpty()) {
                    etDiaryNote.setText(savedNote)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Note load error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
