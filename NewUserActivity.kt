package com.example.silversgymiot

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class NewUserActivity : AppCompatActivity() {

    private lateinit var inputNome: EditText
    private lateinit var inputUsername: EditText
    private lateinit var inputPassword: EditText
    private lateinit var inputNfc: EditText
    private lateinit var btnSalva: Button
    private lateinit var btnIndietro: Button
    private lateinit var txtOutput: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_new_user)

        inputNome = findViewById(R.id.inputNome)
        inputUsername = findViewById(R.id.inputUsernameNuovo)
        inputPassword = findViewById(R.id.inputPasswordNuovo)
        inputNfc = findViewById(R.id.inputNfc)
        btnSalva = findViewById(R.id.btnSalvaUtente)
        btnIndietro = findViewById(R.id.btnIndietroNuovo)
        txtOutput = findViewById(R.id.txtOutputNuovo)

        btnSalva.setOnClickListener {
            aggiungiUtente()
        }

        btnIndietro.setOnClickListener {
            finish()
        }
    }

    private fun aggiungiUtente() {
        val nome = inputNome.text.toString().trim()
        val username = inputUsername.text.toString().trim()
        val password = inputPassword.text.toString().trim()
        val nfc = inputNfc.text.toString().trim()

        if (nome.isEmpty() || username.isEmpty() || password.isEmpty() || nfc.isEmpty()) {
            txtOutput.text = "Compila tutti i campi"
            return
        }

        val json = JSONObject()
        json.put("nome", nome)
        json.put("username", username)
        json.put("password", password)
        json.put("ruolo", "utente")
        json.put("nfc_id", nfc)
        json.put("abbonamento_attivo", 1)

        txtOutput.text = "Invio dati..."

        thread {
            try {
                val url = URL("${ApiConfig.BASE_URL}/utenti/nuovo")
                val conn = url.openConnection() as HttpURLConnection

                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val writer = OutputStreamWriter(conn.outputStream)
                writer.write(json.toString())
                writer.flush()
                writer.close()

                val response = conn.inputStream.bufferedReader().readText()

                runOnUiThread {
                    txtOutput.text = JsonUtils.formattaRisposta(response)
                }

            } catch (e: Exception) {
                runOnUiThread {
                    txtOutput.text = "Errore:\n${e.message}"
                }
            }
        }
    }
}