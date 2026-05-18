package com.example.silversgymiot

import org.json.JSONArray
import org.json.JSONObject

object JsonUtils {

    fun formattaGenerico(raw: String, endpoint: String): String {
        return when {
            endpoint == "/utenti" -> formattaUtenti(raw)

            endpoint.startsWith("/utente/") -> formattaUtente(raw)

            endpoint == "/sessioni/dettaglio" -> formattaSessioniDettaglio(raw)

            endpoint.startsWith("/sessioni/utente/") && endpoint.endsWith("/dettaglio") ->
                formattaSessioniDettaglio(raw)

            endpoint == "/sessioni" -> formattaSessioni(raw)

            endpoint.startsWith("/sessioni/utente/") -> formattaSessioni(raw)

            else -> formattaRisposta(raw)
        }
    }

    fun formattaRisposta(raw: String): String {
        return try {
            if (raw.trim().startsWith("[")) JSONArray(raw).toString(4)
            else JSONObject(raw).toString(4)
        } catch (e: Exception) {
            raw
        }
    }

    private fun formattaUtenti(raw: String): String {
        return try {
            val array = JSONArray(raw)

            if (array.length() == 0) return "Nessun utente trovato"

            val sb = StringBuilder()

            for (i in 0 until array.length()) {
                val u = array.getJSONObject(i)

                sb.append("UTENTE ${i + 1}\n")
                sb.append("Nome: ${u.optString("nome", "-")}\n")
                sb.append("Username: ${u.optString("username", "-")}\n")
                sb.append("Ruolo: ${u.optString("ruolo", "-")}\n")
                sb.append("NFC: ${u.optString("nfc_id", "-")}\n")
                sb.append("Abbonamento: ${if (u.optInt("abbonamento_attivo", 0) == 1) "Attivo" else "Scaduto"}\n")
                sb.append("\n----------------------\n\n")
            }

            sb.toString()

        } catch (e: Exception) {
            raw
        }
    }

    private fun formattaUtente(raw: String): String {
        return try {
            val array = JSONArray(raw)

            if (array.length() == 0) return "Utente non trovato"

            val u = array.getJSONObject(0)

            """
            Nome: ${u.optString("nome", "-")}
            Username: ${u.optString("username", "-")}
            Ruolo: ${u.optString("ruolo", "-")}
            NFC: ${u.optString("nfc_id", "-")}
            Abbonamento: ${if (u.optInt("abbonamento_attivo", 0) == 1) "Attivo" else "Scaduto"}
            """.trimIndent()

        } catch (e: Exception) {
            raw
        }
    }

    private fun formattaSessioni(raw: String): String {
        return try {
            val array = JSONArray(raw)

            if (array.length() == 0) return "Nessuna sessione trovata"

            val sb = StringBuilder()

            for (i in 0 until array.length()) {
                val s = array.getJSONObject(i)

                sb.append("SESSIONE ${s.optString("id", "-")}\n")
                sb.append("Utente ID: ${s.optString("id_utente", "-")}\n")
                sb.append("Inizio: ${s.optString("inizio", "-")}\n")
                sb.append("Fine: ${s.optString("fine", "-")}\n")
                sb.append("Durata: ${s.optString("durata_minuti", "-")} minuti\n")
                sb.append("\n----------------------\n\n")
            }

            sb.toString()

        } catch (e: Exception) {
            raw
        }
    }

    private fun formattaSessioniDettaglio(raw: String): String {
        return try {
            val array = JSONArray(raw)

            if (array.length() == 0) return "Nessuna sessione trovata"

            val sb = StringBuilder()

            for (i in 0 until array.length()) {
                val s = array.getJSONObject(i)

                sb.append("SESSIONE ${s.optString("sessione_id", "-")}\n")
                sb.append("Utente: ${s.optString("utente", "-")}\n")
                sb.append("Inizio: ${s.optString("inizio", "-")}\n")
                sb.append("Fine: ${s.optString("fine", "-")}\n")
                sb.append("Durata: ${s.optString("durata_minuti", "-")} minuti\n")
                sb.append("Esercizio: ${s.optString("esercizio", "-")}\n")
                sb.append("Ripetizioni: ${s.optString("ripetizioni", "0")}\n")
                sb.append("\n----------------------\n\n")
            }

            sb.toString()

        } catch (e: Exception) {
            raw
        }
    }
}