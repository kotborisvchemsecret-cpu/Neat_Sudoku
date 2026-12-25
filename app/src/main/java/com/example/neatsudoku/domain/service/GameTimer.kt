package com.example.neatsudoku.domain.service

class GameTimer {

    private var accumulatedTimeMillis = 0L
    private var sessionStartedAtMillis: Long? = null

    fun resume() {
        if (sessionStartedAtMillis == null) {
            sessionStartedAtMillis = System.currentTimeMillis()
        }
    }

    fun pause() {
        val startedAt = sessionStartedAtMillis ?: return

        accumulatedTimeMillis +=
            (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)

        sessionStartedAtMillis = null
    }

    fun elapsedTimeMillis(): Long {
        val currentSession = sessionStartedAtMillis?.let {
            (System.currentTimeMillis() - it).coerceAtLeast(0L)
        } ?: 0L

        return accumulatedTimeMillis + currentSession
    }

    fun reset() {
        accumulatedTimeMillis = 0L
        sessionStartedAtMillis = null
    }

    fun restore(accumulatedMillis: Long) {
        accumulatedTimeMillis = accumulatedMillis
        sessionStartedAtMillis = null
    }
}