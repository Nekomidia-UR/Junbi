package godot.junbi.note

import godot.annotation.Script
import godot.api.Node2D
import godot.core.Vector2
import godot.extension.connectLambda

@Script
class NoteDispatcher(
    noteOffsets: List<Double>,
    private val noteDuration: Double,
    private val direction: Note.Companion.Direction
) : Node2D() {
    private val noteOffsets = noteOffsets.toMutableList()
    private val noteQueue = mutableListOf<Note>()
    private var timePassed: Double = 0.0
    var isPaused: Boolean = false

    override fun _process(delta: Double) {
        if (!isPaused) {
            timePassed += delta
            if (noteOffsets.isEmpty()) {
                if (getChildCount() == 0) queueFree()
            } else if (timePassed > noteOffsets.first()) {
                createNote(noteDuration - (timePassed - noteOffsets.first()))
                timePassed = 0.0
                noteOffsets.removeAt(0)
            }
        }
    }

    private fun createNote(duration: Double) {
        val note = Note(
            direction,
            duration,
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