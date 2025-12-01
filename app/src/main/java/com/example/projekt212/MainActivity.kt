package com.example.projekt212

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etName = findViewById<EditText>(R.id.etName)
        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSend = findViewById<Button>(R.id.btnSend)
        val btnRead = findViewById<Button>(R.id.btnRead)
        val tvOutput = findViewById<TextView>(R.id.tvOutput)

        btnSend.setOnClickListener {
            val name = etName.text.toString().trim()
            val message = etMessage.text.toString().trim()

            if (name.isEmpty() || message.isEmpty()) {
                Toast.makeText(this, "Uzupełnij imię i wiadomość", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = hashMapOf(
                "name" to name,
                "message" to message,
                "ts" to System.currentTimeMillis()
            )

            db.collection("messages")
                .add(data)
                .addOnSuccessListener {
                    Toast.makeText(this, "Wysłano ✅", Toast.LENGTH_SHORT).show()
                    etMessage.setText("")
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Błąd: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        btnRead.setOnClickListener {
            db.collection("messages")
                .orderBy("ts", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener { result->
                    if (result.isEmpty) {
                        tvOutput.text = "Brak danych w Firestore (kolekcja: messages)."
                        return@addOnSuccessListener
                    }

                    val sb = StringBuilder()
                    for (doc in result.documents) {
                        val name = doc.getString("name") ?: "?"
                        val msg = doc.getString("message") ?: ""
                        sb.append("• ").append(name).append(": ").append(msg).append("\n")
                    }
                    tvOutput.text = sb.toString()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Błąd: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
