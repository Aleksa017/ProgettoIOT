package com.example.silversgymiot

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var inputUsername: EditText
    private lateinit var inputPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtRuolo: TextView
    private lateinit var txtRisultato: TextView
    private lateinit var areaUtente: LinearLayout
    private lateinit var areaAdmin: LinearLayout

    private lateinit var btnMieiDati: Button
    private lateinit var btnMieSessioni: Button
    private lateinit var btnAdminUtenti: Button
    private lateinit var btnAdminSessioni: Button
    private lateinit var btnNuovoUtente: Button

    private var userId = 0
    private var ruolo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        inputUsername = findViewById(R.id.inputUsername)
        inputPassword = findViewById(R.id.inputPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtRuolo = findViewById(R.id.txtRuolo)
        txtRisultato = findViewById(R.id.txtRisultato)
        areaUtente = findViewById(R.id.areaUtente)
        areaAdmin = findViewById(R.id.areaAdmin)

        btnMieiDati = findViewById(R.id.btnMieiDati)
        btnMieSessioni = findViewById(R.id.btnMieSessioni)
        btnAdminUtenti = findViewById(R.id.btnAdminUtenti)
        btnAdminSessioni = findViewById(R.id.btnAdminSessioni)
        btnNuovoUtente = findViewById(R.id.btnNuovoUtente)

        btnLogin.setOnClickListener {
            login()
        }

        btnMieiDati.setOnClickListener {
            apriPagina("I miei dati", "/utente/$userId")
        }

        btnMieSessioni.setOnClickListener {
            apriPagina("Le mie sessioni", "/sessioni/utente/$userId/dettaglio")
        }

        btnAdminUtenti.setOnClickListener {
            apriPagina("Gestione utenti", "/utenti")
        }

        btnAdminSessioni.setOnClickListener {
            apriPagina("Tutte le sessioni", "/sessioni/dettaglio")
        }

        btnNuovoUtente.setOnClickListener {
            startActivity(Intent(this, NewUserActivity::class.java))
        }

        avviaMQTT()
    }

    private fun login() {
        val username = inputUsername.text.toString().trim()
        val password = inputPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            txtRisultato.text = "Inserisci username e password"
            return
        }

        val json = JSONObject()
        json.put("username", username)
        json.put("password", password)

        thread {
            try {
                val url = URL("${ApiConfig.BASE_URL}/login")
                val conn = url.openConnection() as HttpURLConnection

                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val writer = OutputStreamWriter(conn.outputStream)
                writer.write(json.toString())
                writer.flush()
                writer.close()

                val response = conn.inputStream.bufferedReader().readText()
                val obj = JSONObject(response)

                runOnUiThread {
                    if (obj.getBoolean("success")) {
                        val user = obj.getJSONObject("user")

                        userId = user.getInt("id")
                        ruolo = user.getString("ruolo")

                        txtRuolo.text = "Accesso: ${user.getString("nome")} ($ruolo)"
                        txtRisultato.text = "Login effettuato correttamente"

                        if (ruolo == "admin") {
                            areaAdmin.visibility = View.VISIBLE
                            areaUtente.visibility = View.VISIBLE
                        } else {
                            areaAdmin.visibility = View.GONE
                            areaUtente.visibility = View.VISIBLE
                        }

                    } else {
                        txtRuolo.text = "Login fallito"
                        txtRisultato.text = obj.optString("message", "Credenziali non valide")
                        areaAdmin.visibility = View.GONE
                        areaUtente.visibility = View.GONE
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    txtRisultato.text = "Errore login:\n${e.message}"
                }
            }
        }
    }

    private fun apriPagina(titolo: String, endpoint: String) {
        val intent = Intent(this, DataActivity::class.java)
        intent.putExtra("titolo", titolo)
        intent.putExtra("endpoint", endpoint)
        startActivity(intent)
    }

    private fun avviaMQTT() {
        MqttManager.connect(
            onMessage = { topic, message ->
                runOnUiThread {

                    val testo = when (topic) {
                        "palestra/accessi" -> "ACCESSO LIVE\n$message"

                        "palestra/esercizio" -> {
                            when {
                                message.startsWith("EXERCISE_PREVIEW:") ->
                                    "Esercizio in anteprima:\n${message.replace("EXERCISE_PREVIEW:", "")}"

                                message.startsWith("EXERCISE_SELECTED:") ->
                                    "Esercizio selezionato:\n${message.replace("EXERCISE_SELECTED:", "")}"

                                else -> "ESERCIZIO LIVE\n$message"
                            }
                        }

                        "palestra/reps" -> {
                            val parti = message.split(":")
                            if (parti.size >= 3) {
                                "RIPETIZIONI LIVE\nEsercizio: ${parti[1]}\nRipetizioni: ${parti[2]}"
                            } else {
                                "RIPETIZIONI LIVE\n$message"
                            }
                        }

                        "palestra/database/update" -> "DATABASE AGGIORNATO\n$message"

                        else -> "AGGIORNAMENTO LIVE\nTopic: $topic\nMessaggio: $message"
                    }

                    txtRisultato.text = testo
                }
            },
            onStatus = { status ->
                runOnUiThread {
                    txtRisultato.text = status
                }
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        MqttManager.disconnect()
    }
}