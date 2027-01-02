package godot.junbi.note

import godot.annotation.Script
import godot.api.Node2D
import godot.core.Vector2
import godot.extension.connectLambda
import godot.junbi.necchart.NoteArray

@Script
class NoteDispatcher(
    noteOffsets: List<Double>,
    private val noteDuration: Double,
    private val direction: Note.Companion.Direction,
    private val holdList: List<Boolean>,
    private val holdDurationList: List<Double?>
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

    companion object {
        fun dispatchNoteArray(
            noteArray: NoteArray,
            direction: Note.Companion.Direction,
            noteDuration: Double
        ): NoteDispatcher {
            val noteOffsets = mutableListOf<Double>()
            val holdList = mutableListOf<Boolean>()
            val holdDurationList = mutableListOf<Double?>()

            noteArray.toNodeNoteList(direction).forEach { note ->
                noteOffsets.add(note.timeLeft)
                holdList.add(note.isHold)
                holdDurationList.add(note.holdDuration)
            }

            return NoteDispatcher(
                noteOffsets,
                noteDuration,
                direction,
                holdList,
                holdDurationList
            )
        }
    }
}