package com.example.silversgymiot

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.URL
import kotlin.concurrent.thread

class DataActivity : AppCompatActivity() {

    private lateinit var txtTitolo: TextView
    private lateinit var txtDati: TextView
    private lateinit var btnAggiorna: Button
    private lateinit var btnIndietro: Button

    private var endpoint = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_data)

        txtTitolo = findViewById(R.id.txtTitolo)
        txtDati = findViewById(R.id.txtDati)
        btnAggiorna = findViewById(R.id.btnAggiorna)
        btnIndietro = findViewById(R.id.btnIndietro)

        val titolo = intent.getStringExtra("titolo") ?: "Dati"
        endpoint = intent.getStringExtra("endpoint") ?: ""

        txtTitolo.text = titolo

        btnAggiorna.setOnClickListener {
            caricaDati()
        }

        btnIndietro.setOnClickListener {
            finish()
        }

        caricaDati()
    }

    private fun caricaDati() {
        txtDati.text = "Caricamento..."

        thread {
            try {
                val response = URL(ApiConfig.BASE_URL + endpoint).readText()
                val testoFormattato = JsonUtils.formattaGenerico(response, endpoint)

                runOnUiThread {
                    txtDati.text = testoFormattato
                }

            } catch (e: Exception) {
                runOnUiThread {
                    txtDati.text = "Errore connessione:\n${e.message}"
                }
            }
        }
    }
}