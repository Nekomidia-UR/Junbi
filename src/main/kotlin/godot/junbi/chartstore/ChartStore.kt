package godot.junbi.chartstore

import godot.annotation.Register
import godot.annotation.Script
import godot.junbi.necchart.NecchartHeader
import java.io.File
import java.io.IOError
import kotlin.random.Random

@Script
class ChartStore {
    private lateinit var chartStoreBasePath: String
    private val managed = mutableMapOf<String, NecchartHeader>()
    private val idRegex = Regex("""(l_|s_)[0-9a-f]{32}""")

    @Register
    fun load(path: String) {
        chartStoreBasePath = path
        val chartStoreFile = File(chartStoreBasePath)
        // Add all files from the ChartStore location specified into the list of managed charts
        chartStoreFile.listFiles()?.forEach {
            if (filterId(it.name)) {
                val loadResult = tryLoadChart(it.name, chartStoreBasePath)
                if (loadResult != null) managed[loadResult.first] = loadResult.second
            }
        }
    }

    @Register
    fun addChartToStore(path: String): Boolean {
        val newId = generateLocalId()
        val sourceFile = File(path)
        val targetFile = File("$chartStoreBasePath/$newId")
        sourceFile.copyTo(targetFile)

        val loadResult = tryLoadChart(newId, chartStoreBasePath)
        // Ensure that the chart is loadable and unique, no duplicates allowed
        if (loadResult == null || managed.any { it.value == loadResult.second }) {
            targetFile.deleteRecursively()
            return false
        }
        managed[newId] = loadResult.second
        return true
    }

    @Register
    fun list(query: String?, strict: Boolean = true): List<NecchartHeader> {
        val allNamedCharts = managed.map {it.value }
        if (query == null) return allNamedCharts

        return if (strict) {
            allNamedCharts.filter { it.songName.startsWith(query) }
        } else {
            TODO("Fuzzy search is needed here, not added yet")
        }
    }

    @Register
    fun getIdOf(chartHeader: NecchartHeader) = managed.firstNotNullOf { it.value == chartHeader }

    @Register
    fun deleteChart(chartId: String): Boolean {
        val targetFile = File("$chartStoreBasePath/$chartId")
        if (!targetFile.exists()) return false
        managed.remove(chartId)
        return targetFile.deleteRecursively()
    }

    @Register
    fun scanUpdate() {
        TODO("Not implemented yet, server functionality is needed for this")
    }

    private fun tryLoadChart(name: String, basePath: String): Pair<String, NecchartHeader>? {
        return try {
            Pair(name, NecchartHeader.readFromFile(File("$basePath/$name/chart.neko")))
        } catch (_: IOError) {
            null
        }
    }

    private fun filterId(name: String): Boolean = idRegex.matches(name)

    @OptIn(ExperimentalUnsignedTypes::class)
    private fun generateLocalId(): String {
        while (true) {
            val stringBuilder = StringBuilder("l_")
            Random.nextBytes(16).toUByteArray().forEach { byte ->
                val byteString = byte.toString(radix = 16)
                stringBuilder.append(if (byteString.length == 2) byteString else "0$byteString")
            }
            val result = stringBuilder.toString()
            if (!File("$chartStoreBasePath/$result").exists()) {
                return result
            }
        }
    }
}