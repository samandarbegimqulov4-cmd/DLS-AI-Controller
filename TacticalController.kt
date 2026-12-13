package com.example.dlscontroller

class TacticalController {

    var enabled = true
    var continuousPass = true
    var passPower = 0.8f
    var attackPower = 0.7f
    var autoAnalyze = true

    fun activate(): String {
        enabled = true
        return "Tactical Controller activated"
    }

    fun deactivate(): String {
        enabled = false
        return "Tactical Controller deactivated"
    }

    fun setPassPower(value: Float) {
        passPower = value.coerceIn(0f, 1f)
    }

    fun setAttackPower(value: Float) {
        attackPower = value.coerceIn(0f, 1f)
    }

    fun toggleContinuousPass() {
        continuousPass = !continuousPass
    }

    fun toggleAutoAnalyze() {
        autoAnalyze = !autoAnalyze
    }

    fun status(): String {
        return if (enabled) "Controller ON" else "Controller OFF"
    }
}
