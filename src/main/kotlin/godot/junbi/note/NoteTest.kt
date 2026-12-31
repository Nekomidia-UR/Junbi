package godot.junbi.note

import godot.annotation.Script
import godot.api.Button
import godot.api.Control
import godot.api.OptionButton
import godot.api.TextEdit
import godot.core.NodePath
import godot.core.Vector2
import godot.extension.connectLambda

@Script
class NoteTest : Control() {
	private lateinit var noteCreateButton: Button
	private lateinit var directionButton: OptionButton
	private lateinit var durationInputBox: TextEdit
	private val noteQueue = mutableListOf<Note>()

	override fun _ready() {
		noteCreateButton = getNode(NodePath("%NoteCreateBTN")) as Button
		directionButton = getNode(NodePath("%DirectionOBN")) as OptionButton
		durationInputBox = getNode(NodePath("%DurationTED")) as TextEdit

		noteCreateButton.pressed.connectLambda { createNote() }
	}

	private fun createNote() {
		val note = Note(
			Note.Companion.Direction.fromString(directionButton.getItemText(directionButton.getSelectedId())),
			durationInputBox.text.toDouble(),
			noteQueue.isEmpty()
		)
		addChild(note)
		note.position = Vector2(200, 200)
		note.unloaded.connectLambda { noteQueueUpdate() }
		noteQueue.add(note)
	}

	private fun noteQueueUpdate() {
		noteQueue.removeFirst()
		if (noteQueue.isNotEmpty()) {
			noteQueue.first().isNext = true
		}
	}
}
