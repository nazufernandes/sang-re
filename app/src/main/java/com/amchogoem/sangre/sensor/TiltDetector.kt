package com.amchogoem.sangre.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

enum class TiltAction {
    CORRECT,
    PASS
}

/**
 * Pure state machine for forehead tilt detection with neutral-zone hysteresis and cooldown.
 *
 * In Android sensor coordinates, when the phone is held vertically against the forehead:
 * - Upright (neutral): Z ~ 0 m/s^2
 * - Tilted down (screen toward floor): Z < -triggerThreshold (CORRECT)
 * - Tilted up (screen toward ceiling): Z > +triggerThreshold (PASS)
 */
class TiltStateMachine(
    private val triggerThreshold: Float = 5.5f,
    private val neutralThreshold: Float = 3.0f,
    private val cooldownMs: Long = 450L
) {
    private var isArmed: Boolean = true
    private var lastTriggerTimeMs: Long = 0L

    fun reset() {
        isArmed = true
        lastTriggerTimeMs = 0L
    }

    fun onZGravity(z: Float, nowMs: Long): TiltAction? {
        if (!isArmed) {
            if (abs(z) <= neutralThreshold && (nowMs - lastTriggerTimeMs) >= cooldownMs) {
                isArmed = true
            }
            return null
        }

        if ((nowMs - lastTriggerTimeMs) < cooldownMs) {
            return null
        }

        return when {
            z <= -triggerThreshold -> {
                isArmed = false
                lastTriggerTimeMs = nowMs
                TiltAction.CORRECT
            }
            z >= triggerThreshold -> {
                isArmed = false
                lastTriggerTimeMs = nowMs
                TiltAction.PASS
            }
            else -> null
        }
    }
}

class TiltDetector(
    context: Context,
    private val onTiltAction: (TiltAction) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gravitySensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val stateMachine = TiltStateMachine()
    private var filteredZ: Float = 0f
    private var hasSample: Boolean = false

    val isSensorAvailable: Boolean
        get() = gravitySensor != null

    fun start() {
        val sensor = gravitySensor ?: return
        stateMachine.reset()
        hasSample = false
        filteredZ = 0f
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rawZ = event.values[2]
        filteredZ = if (!hasSample) {
            hasSample = true
            rawZ
        } else {
            // Light low-pass filter to smooth out hand jitter
            filteredZ * 0.65f + rawZ * 0.35f
        }

        val action = stateMachine.onZGravity(filteredZ, System.currentTimeMillis())
        if (action != null) {
            onTiltAction(action)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
