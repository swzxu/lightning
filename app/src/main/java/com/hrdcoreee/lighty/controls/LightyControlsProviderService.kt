package com.hrdcoreee.lighty.controls

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.drawable.Icon
import android.os.Build
import android.service.controls.Control
import android.service.controls.ControlsProviderService
import android.service.controls.DeviceTypes
import android.service.controls.actions.BooleanAction
import android.service.controls.actions.CommandAction
import android.service.controls.actions.ControlAction
import android.service.controls.actions.FloatAction
import android.service.controls.templates.RangeTemplate
import android.service.controls.templates.ToggleRangeTemplate
import androidx.annotation.RequiresApi
import com.hrdcoreee.lighty.MainActivity
import com.hrdcoreee.lighty.R
import com.hrdcoreee.lighty.ble.ConnectionState
import com.hrdcoreee.lighty.ble.LightyBleManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.Flow
import java.util.function.Consumer
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.R)
class LightyControlsProviderService : ControlsProviderService() {

    override fun createPublisherForAllAvailable(): Flow.Publisher<Control> {
        return Flow.Publisher { subscriber ->
            subscriber.onSubscribe(object : Flow.Subscription {
                private var requested = false
                override fun request(n: Long) {
                    if (!requested && n > 0) {
                        requested = true
                        subscriber.onNext(buildStatelessControl(this@LightyControlsProviderService))
                        subscriber.onComplete()
                    }
                }

                override fun cancel() {}
            })
        }
    }

    override fun createPublisherFor(controlIds: MutableList<String>): Flow.Publisher<Control> {
        return Flow.Publisher { subscriber ->
            val job = SupervisorJob()
            val scope = CoroutineScope(Dispatchers.Main.immediate + job)

            subscriber.onSubscribe(object : Flow.Subscription {
                private var started = false
                override fun request(n: Long) {
                    if (!started && n > 0) {
                        started = true
                        scope.launch {
                            val bleManager = LightyBleManager.getInstance(this@LightyControlsProviderService)
                            // Initial state
                            subscriber.onNext(buildStatefulControl(this@LightyControlsProviderService, bleManager))
                            // Stream updates
                            bleManager.stateUpdates.collect {
                                subscriber.onNext(buildStatefulControl(this@LightyControlsProviderService, bleManager))
                            }
                        }
                    }
                }

                override fun cancel() {
                    scope.cancel()
                }
            })
        }
    }

    override fun createPublisherForSuggested(): Flow.Publisher<Control> {
        return createPublisherForAllAvailable()
    }

    override fun performControlAction(
        controlId: String,
        action: ControlAction,
        consumer: Consumer<Int>
    ) {
        if (controlId != CONTROL_ID) {
            consumer.accept(ControlAction.RESPONSE_FAIL)
            return
        }

        val bleManager = LightyBleManager.getInstance(this)

        when (action) {
            is BooleanAction -> {
                bleManager.setPower(action.newState)
                consumer.accept(ControlAction.RESPONSE_OK)
            }

            is FloatAction -> {
                val brightness = (action.newValue / 100f).coerceIn(0.01f, 1f)
                if (!bleManager.isOn.value) {
                    bleManager.setPower(true)
                }
                bleManager.onBrightnessChange(brightness)
                consumer.accept(ControlAction.RESPONSE_OK)
            }

            is CommandAction -> {
                bleManager.togglePower()
                consumer.accept(ControlAction.RESPONSE_OK)
            }

            else -> {
                consumer.accept(ControlAction.RESPONSE_UNKNOWN)
            }
        }
    }

    companion object {
        const val CONTROL_ID = "lighty_led_strip"

        private fun createPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun buildStatelessControl(context: Context): Control {
            return Control.StatelessBuilder(CONTROL_ID, createPendingIntent(context))
                .setTitle(context.getString(R.string.controls_strip_title))
                .setSubtitle(context.getString(R.string.app_name))
                .setDeviceType(DeviceTypes.TYPE_LIGHT)
                .setCustomIcon(Icon.createWithResource(context, R.drawable.ic_lightbulb))
                .build()
        }

        fun buildStatefulControl(context: Context, bleManager: LightyBleManager): Control {
            val bound = bleManager.boundDevice.value
            val isOn = bleManager.isOn.value
            val brightness = bleManager.value.value
            val connState = bleManager.connectionState.value

            val title = bound?.name?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.controls_strip_title)

            val statusText = when {
                bound == null -> context.getString(R.string.widget_status_unbound)
                connState == ConnectionState.CONNECTING -> context.getString(R.string.widget_status_connecting)
                isOn -> context.getString(R.string.controls_status_on)
                else -> context.getString(R.string.controls_status_off)
            }

            val rangeTemplate = RangeTemplate(
                "brightness_range",
                0f,
                100f,
                (brightness * 100f).coerceIn(0f, 100f),
                1f,
                "%.0f%%"
            )

            val toggleRangeTemplate = ToggleRangeTemplate(
                "strip_toggle_range",
                isOn,
                if (isOn) context.getString(R.string.widget_turn_off) else context.getString(R.string.widget_turn_on),
                rangeTemplate
            )

            val tileColor = com.hrdcoreee.lighty.ui.theme.getSafeTileAccentColor(
                bleManager.hue.value,
                bleManager.saturation.value,
                bleManager.value.value
            )

            val builder = Control.StatefulBuilder(CONTROL_ID, createPendingIntent(context))
                .setTitle(title)
                .setDeviceType(DeviceTypes.TYPE_LIGHT)
                .setStatus(if (bound != null) Control.STATUS_OK else Control.STATUS_NOT_FOUND)
                .setStatusText(statusText)
                .setControlTemplate(toggleRangeTemplate)
                .setCustomIcon(Icon.createWithResource(context, R.drawable.ic_lightbulb))
                .setCustomColor(ColorStateList.valueOf(tileColor))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                builder.setAuthRequired(false)
            }

            return builder.build()
        }
    }
}
