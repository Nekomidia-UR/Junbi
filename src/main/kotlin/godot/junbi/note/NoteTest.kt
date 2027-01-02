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
	private lateinit var noteDispatcherButton: Button
	private lateinit var noteDispatcherOffsetsInput: TextEdit
	private val noteQueue = mutableListOf<Note>()

	override fun _ready() {
		noteCreateButton = getNode(NodePath("%NoteCreateBTN")) as Button
		directionButton = getNode(NodePath("%DirectionOBN")) as OptionButton
		durationInputBox = getNode(NodePath("%DurationTED")) as TextEdit
		noteDispatcherButton = getNode(NodePath("%NoteDispatcherBTN")) as Button
		noteDispatcherOffsetsInput = getNode(NodePath("%DispatcherOffsetsTED")) as TextEdit

		noteCreateButton.pressed.connectLambda { createNote() }
		noteDispatcherButton.pressed.connectLambda { dispatchNotes() }
	}

	private fun createNote() {
		val note = Note(
			makeDirection(),
			durationInputBox.text.toDouble(),
			noteQueue.isEmpty()
		)
		addChild(note)
		note.position = Vector2(200, 200)
		note.unloaded.connectLambda { noteQueueUpdate() }
		noteQueue.add(note)
	}

	private fun dispatchNotes() {
		val offsets = noteDispatcherOffsetsInput.text.split(",").map { it.trim().toDouble() }
		val noteDispatcher = NoteDispatcher(
			offsets,
			durationInputBox.text.toDouble(),
			makeDirection(),
			offsets.map { false },
			offsets.map { null }

		)
		addChild(noteDispatcher)
	}

	private fun makeDirection(): Note.Companion.Direction =
		Note.Companion.Direction.fromString(directionButton.getItemText(directionButton.getSelectedId()))

	private fun noteQueueUpdate() {
		noteQueue.removeFirst()
		if (noteQueue.isNotEmpty()) {
			noteQueue.first().isNext = true
		}
	}
}
