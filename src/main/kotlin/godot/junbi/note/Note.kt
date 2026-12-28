package godot.junbi.note

import godot.annotation.Script
import godot.api.InputEvent
import godot.api.InputEventKey
import godot.api.Label
import godot.api.Sprite2D
import godot.api.Texture2D
import godot.core.Key
import godot.core.Vector2
import godot.core.signal0
import godot.global.GD

@Script
class Note(
    val direction: Direction,
    var timeLeft: Double,
    var isNext: Boolean = true
) : Sprite2D() {
    private lateinit var debugLabel: Label
    val unloaded by signal0()

    override fun _ready() {
        debugLabel = Label()
        addChild(debugLabel)
        debugLabel.text = timeLeft.toString()
        debugLabel.setPosition(Vector2(64, 0))
        texture = direction.getIcon()
    }

    override fun _process(delta: Double) {
        timeLeft -= delta
        debugLabel.text = timeLeft.toString()
        if (timeLeft < HIT_TIMEOUT) {
            GD.print("Missed note")
            unloaded.emit()
            queueFree()
        }
    }

    override fun _input(event: InputEvent) {
        if (!isNext) return
        if (timeLeft > HIT_TIME_MIN) return
        if (event.isClass("InputEventKey")) {
            val keyEvent = event as? InputEventKey ?: return
            if (keyEvent.keycode == direction.toKeyCode()) {
                GD.print("Hit note with remaining time = $timeLeft")
                unloaded.emit()
                queueFree()
            }
        }
    }

    companion object {
        const val HIT_TIME_MIN: Double = 2.0
        const val HIT_TIMEOUT: Double = -2.0
        val arrowTextureUp: Texture2D = GD.load("res://resources/textures/arrow_up.png")!!
        val arrowTextureRight: Texture2D = GD.load("res://resources/textures/arrow_right.png")!!
        val arrowTextureDown: Texture2D = GD.load("res://resources/textures/arrow_down.png")!!
        val arrowTextureLeft: Texture2D = GD.load("res://resources/textures/arrow_left.png")!!

        enum class Direction {
            UP,
            RIGHT,
            DOWN,
            LEFT;

            fun toKeyCode(): Key {
                return when (this) {
                    UP -> Key.UP
                    RIGHT -> Key.RIGHT
                    DOWN -> Key.DOWN
                    LEFT -> Key.LEFT
                }
            }

            fun getIcon(): Texture2D {
                return when (this) {
                    UP -> arrowTextureUp
                    RIGHT -> arrowTextureRight
                    DOWN -> arrowTextureDown
                    LEFT -> arrowTextureLeft
                }
            }

            companion object {
                fun fromString(string: String): Direction {
                    return when (string) {
                        "UP" -> UP
                        "RIGHT" -> RIGHT
                        "DOWN" -> DOWN
                        "LEFT" -> LEFT
                        else -> throw IllegalArgumentException("Argument given is not a valid Note.Companion.Direction")
                    }
                }
            }
        }
    }
}