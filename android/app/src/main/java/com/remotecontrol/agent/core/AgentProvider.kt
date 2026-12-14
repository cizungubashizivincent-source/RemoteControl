package com.remotecontrol.agent.core

import android.content.Context
import com.remotecontrol.agent.service.ConnectionService

/**
 * Fournit l'instance courante du client WebSocket aux modules.
 * Le ConnectionService l'enregistre à la création.
 */
object AgentProvider {
    @Volatile
    var client: AgentClient? = null
        private set

    fun register(client: AgentClient) {
        this.client = client
    }

    fun unregister(client: AgentClient) {
        if (this.client === client) this.client = null
    }
}