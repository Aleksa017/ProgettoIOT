package com.example.silversgymiot

import org.eclipse.paho.client.mqttv3.*

object MqttManager {

    private var client: MqttClient? = null

    fun connect(onMessage: (String, String) -> Unit, onStatus: (String) -> Unit) {
        Thread {
            try {
                val clientId = "SilverGym_" + System.currentTimeMillis()

                client = MqttClient(ApiConfig.MQTT_HOST, clientId, null)

                val options = MqttConnectOptions()
                options.isCleanSession = true
                options.connectionTimeout = 10
                options.keepAliveInterval = 20

                client?.setCallback(object : MqttCallback {
                    override fun connectionLost(cause: Throwable?) {
                        onStatus("MQTT disconnesso")
                    }

                    override fun messageArrived(topic: String?, message: MqttMessage?) {
                        onMessage(topic ?: "-", message?.toString() ?: "")
                    }

                    override fun deliveryComplete(token: IMqttDeliveryToken?) {}
                })

                client?.connect(options)

                client?.subscribe("palestra/accessi")
                client?.subscribe("palestra/esercizio")
                client?.subscribe("palestra/reps")
                client?.subscribe("palestra/database/update")

                onStatus("MQTT connesso")

            } catch (e: Exception) {
                onStatus("Errore MQTT: ${e.message}")
            }
        }.start()
    }

    fun disconnect() {
        try {
            client?.disconnect()
            client?.close()
        } catch (_: Exception) {}
    }
}