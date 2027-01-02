package godot.junbi.note

import godot.annotation.Script
import godot.api.ImageTexture
import godot.api.InputEvent
import godot.api.InputEventKey
import godot.api.Label
import godot.api.Sprite2D
import godot.api.Texture2D
import godot.core.ClockDirection
import godot.core.Key
import godot.core.Vector2
import godot.core.signal0
import godot.global.GD

@Script
class Note(
	val direction: Direction,
	var timeLeft: Double,
	var isNext: Boolean = true,
	val isHold: Boolean = false, // TODO: implement hold logic
	val holdDuration: Double? = null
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
		val arrowTextures: List<ImageTexture> = rotations(GD.load("res://assets/textures/ArrowPlaceholder.png")!!)

		fun rotations(source: Texture2D): List<ImageTexture> =
			(0..3).map { turns ->
				val image = source.getImage()!!
				if (image.isCompressed()) image.decompress()
				repeat(turns) { image.rotate90(ClockDirection.CLOCKWISE) }
				ImageTexture.createFromImage(image)!!
			}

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

			fun getIcon(): ImageTexture = arrowTextures[this.ordinal]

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
