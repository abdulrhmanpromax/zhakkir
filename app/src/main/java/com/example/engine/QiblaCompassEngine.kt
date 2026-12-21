package com.example.engine

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Qibla
import com.example.domain.model.QiblaCompassState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * High-precision Qibla Compass Engine:
 * - Primary: Sensor.TYPE_ROTATION_VECTOR with remapCoordinateSystem.
 * - Automatic Fallback: Accelerometer + Magnetometer with Low-Pass Filter.
 * - True North Correction via GeomagneticField.declination.
 * - Low accuracy detection (Figure-8 calibration card) & magnetic interference warning.
 * - Graceful numeric preview fallback when running inside emulators without magnetometer.
 */
class QiblaCompassEngine(private val context: Context) {

    fun observeQibla(latitude: Double, longitude: Double): Flow<QiblaCompassState> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val distanceKm = haversineKm(latitude, longitude, 21.422487, 39.826206).roundToInt()
        val isInsideMakkah = distanceKm <= 5
        val qiblaBearing = if (isInsideMakkah) 0f else Qibla(Coordinates(latitude, longitude)).direction.toFloat()

        val declination = try {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } catch (_: Exception) {
            0f
        }

        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magnetSensor == null))) {
            // Emulator / hardware-free honest state
            trySend(
                QiblaCompassState(
                    hasHardwareSensor = false,
                    usingFallbackSensors = false,
                    headingTrueNorth = 0f,
                    qiblaBearing = qiblaBearing,
                    relativeAngle = qiblaBearing,
                    isAligned = isInsideMakkah,
                    needsCalibration = false,
                    magneticInterference = false,
                    distanceKmToKaaba = distanceKm,
                    isInsideMakkah = isInsideMakkah
                )
            )
            awaitClose { }
            return@callbackFlow
        }

        val useRotationVector = rotationSensor != null
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasAccel = false
        var hasMag = false
        var smoothedHeading = 0f
        var needsCalibration = false
        var magneticInterference = false
        val alpha = 0.16f

        fun emitHeading(rawMagneticAzimuthDeg: Float) {
            val trueNorth = ((rawMagneticAzimuthDeg + declination) % 360f + 360f) % 360f
            // Shortest circular interpolation for smooth needle
            var delta = trueNorth - smoothedHeading
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            smoothedHeading = ((smoothedHeading + alpha * delta) % 360f + 360f) % 360f

            val relative = if (isInsideMakkah) 0f else ((qiblaBearing - smoothedHeading) % 360f + 360f) % 360f
            val signedDiff = if (relative > 180f) relative - 360f else relative
            val aligned = isInsideMakkah || kotlin.math.abs(signedDiff) <= 4.5f

            trySend(
                QiblaCompassState(
                    hasHardwareSensor = true,
                    usingFallbackSensors = !useRotationVector,
                    headingTrueNorth = smoothedHeading,
                    qiblaBearing = qiblaBearing,
                    relativeAngle = relative,
                    isAligned = aligned,
                    needsCalibration = needsCalibration,
                    magneticInterference = magneticInterference,
                    distanceKmToKaaba = distanceKm,
                    isInsideMakkah = isInsideMakkah
                )
            )
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.remapCoordinateSystem(
                            rotationMatrix,
                            SensorManager.AXIS_X,
                            SensorManager.AXIS_Y,
                            remappedMatrix
                        )
                        SensorManager.getOrientation(remappedMatrix, orientationAngles)
                        val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        emitHeading(azimuthDeg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        for (i in 0..2) gravity[i] = gravity[i] + alpha * (event.values[i] - gravity[i])
                        hasAccel = true
                        if (hasMag && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.remapCoordinateSystem(
                                rotationMatrix,
                                SensorManager.AXIS_X,
                                SensorManager.AXIS_Y,
                                remappedMatrix
                            )
                            SensorManager.getOrientation(remappedMatrix, orientationAngles)
                            emitHeading(Math.toDegrees(orientationAngles[0].toDouble()).toFloat())
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val magnitude = sqrt(
                            event.values[0] * event.values[0] +
                                event.values[1] * event.values[1] +
                                event.values[2] * event.values[2]
                        )
                        // Earth magnetic field is typically 25..65 microTesla
                        magneticInterference = magnitude < 18f || magnitude > 75f
                        for (i in 0..2) geomagnetic[i] = geomagnetic[i] + alpha * (event.values[i] - geomagnetic[i])
                        hasMag = true
                        if (hasAccel && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.remapCoordinateSystem(
                                rotationMatrix,
                                SensorManager.AXIS_X,
                                SensorManager.AXIS_Y,
                                remappedMatrix
                            )
                            SensorManager.getOrientation(remappedMatrix, orientationAngles)
                            emitHeading(Math.toDegrees(orientationAngles[0].toDouble()).toFloat())
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    needsCalibration = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                        accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
                }
            }
        }

        if (useRotationVector) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            if (magnetSensor != null) {
                sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
