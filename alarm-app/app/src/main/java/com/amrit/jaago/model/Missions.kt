package com.amrit.jaago.model

import org.json.JSONArray
import org.json.JSONObject

enum class MathDifficulty(val id: String, val title: String) {
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard");

    companion object {
        fun from(id: String?): MathDifficulty = values().firstOrNull { it.id == id } ?: MEDIUM
    }
}

enum class TypingDifficulty(val id: String, val title: String) {
    HARD("hard", "Hard"),
    VERY_HARD("very_hard", "Very hard");

    companion object {
        fun from(id: String?): TypingDifficulty = values().firstOrNull { it.id == id } ?: HARD
    }
}

/** How big the board of the memory mission is, and how many tiles light up on it at first. */
enum class MemoryLevel(val id: String, val title: String, val side: Int, val tiles: Int) {
    EASY("easy", "Easy", 3, 3),
    MEDIUM("medium", "Medium", 4, 4),
    HARD("hard", "Hard", 5, 6);

    companion object {
        fun from(id: String?): MemoryLevel = values().firstOrNull { it.id == id } ?: MEDIUM
    }
}

/** What the quiz asks about. */
enum class Subject(val id: String, val title: String) {
    POLITY("polity", "Polity"),
    HISTORY("history", "History"),
    GEOGRAPHY("geography", "Geography"),
    ECONOMY("economy", "Economy");

    companion object {
        fun from(id: String?): Subject? = values().firstOrNull { it.id == id }
    }
}

/**
 * Things at home that the camera recognises by itself. [classes] are their places in
 * the list the network was trained on, and [sure] is how sure it has to be. Both come
 * from trying it on two thousand pictures of such things (design/README.md).
 */
enum class Item(val id: String, val title: String, val ask: String, val sure: Float, vararg val classes: Int) {
    CUP("cup", "Cup", "a cup", .42f, 46),
    BOTTLE("bottle", "Water bottle", "a water bottle", .42f, 43),
    SINK("sink", "Washbasin", "a washbasin", .32f, 80),
    FRIDGE("fridge", "Fridge", "the fridge", .42f, 81),
    CLOCK("clock", "Wall clock", "a wall clock", .38f, 84),
    CHAIR("chair", "Chair", "a chair", .45f, 61),
    BOOK("book", "Book", "a book", .32f, 83),
    PLANT("plant", "Potted plant", "a potted plant", .30f, 63),
    FRUIT("fruit", "Fruit", "an apple, orange or banana", .42f, 51, 52, 54),
    BACKPACK("backpack", "Backpack", "a backpack", .34f, 26),
    SOFA("sofa", "Sofa", "a sofa", .38f, 62),
    TV("tv", "Television", "the television", .48f, 71),
    LAPTOP("laptop", "Laptop", "a laptop", .48f, 72),
    SCISSORS("scissors", "Scissors", "a pair of scissors", .36f, 86),
    BICYCLE("bicycle", "Bicycle", "a bicycle", .42f, 1),
    MOTORBIKE("motorbike", "Motorbike", "a motorbike or scooter", .42f, 3);

    companion object {
        fun from(id: String?): Item? = values().firstOrNull { it.id == id }

        /** What nearly every home has outside the bedroom. */
        val USUAL = setOf(CUP, BOTTLE, SINK, FRIDGE)
    }
}

/** One hurdle between you and silence. They are run in order. */
sealed class ChallengeSpec {

    abstract val typeId: String

    /** Reach the switch: the room has to become at least [lux] bright. */
    data class Light(val lux: Int = 120) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "light"; val RANGE = 40..600 }
    }

    /** Scan a physical barcode or QR code that you parked in another room. */
    data class Barcode(
        val value: String,
        val format: String,
        val label: String
    ) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "barcode" }
    }

    /** Stand where the evening's [picture] was taken and show the camera the same place. */
    data class PhotoSpot(val picture: String, val label: String) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "spot" }
    }

    data class Maths(
        val difficulty: MathDifficulty,
        val count: Int
    ) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "maths" }
    }

    data class Typing(
        val difficulty: TypingDifficulty,
        val count: Int
    ) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "typing" }
    }

    /** [count] right answers to questions in the style of the Prelims. */
    data class Quiz(val subjects: Set<Subject> = Subject.values().toSet(), val count: Int = 2) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "quiz"; val RANGE = 1..10 }
    }

    /** Tiles light up and go dark; tap them again from memory. */
    data class Memory(val level: MemoryLevel = MemoryLevel.MEDIUM, val count: Int = 3) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "memory"; val RANGE = 1..6 }
    }

    /** Write down what has to be done today. */
    data class Targets(val count: Int = 3) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "targets"; val RANGE = 1..3 }
    }

    data class Steps(val count: Int = 30) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "steps"; val RANGE = 20..200 }
    }

    data class Shake(val count: Int = 40) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "shake"; val RANGE = 20..200 }
    }

    data class Squats(val count: Int = 15) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "squats"; val RANGE = 5..50 }
    }

    /** The app names [count] of these [items]; the camera has to see them. */
    data class FindIt(val items: Set<Item> = Item.USUAL, val count: Int = 1) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "find"; val RANGE = 1..3 }
    }

    /** It cannot be done without the camera. */
    val usesCamera: Boolean get() = this is Barcode || this is PhotoSpot || this is FindIt

    /** It is counted by the sensor that feels the phone move. */
    val usesMotion: Boolean get() = this is Steps || this is Shake || this is Squats

    fun describe(): String = when (this) {
        is Light -> "Switch on the light"
        is Barcode -> if (label.isBlank()) "Scan the saved code" else "Scan: $label"
        is PhotoSpot -> if (label.isBlank()) "Go to your photo spot" else "Photograph: $label"
        is Maths -> "$count ${difficulty.title.lowercase()} maths question" + (if (count == 1) "" else "s")
        is Typing -> "$count ${difficulty.title.lowercase()} passage" + (if (count == 1) "" else "s") + " to type"
        is Quiz -> "$count UPSC question" + (if (count == 1) "" else "s")
        is Memory -> "$count memory round" + (if (count == 1) "" else "s")
        is Targets -> if (count == 1) "Write today’s target" else "Write $count targets for today"
        is Steps -> "Walk $count steps"
        is Shake -> "Shake the phone $count times"
        is Squats -> "Do $count squats"
        is FindIt -> if (count == 1) "Find something at home" else "Find $count things at home"
    }
}

/** Missions as JSON. A kind this version does not know is left out. */
internal object MissionJson {

    fun write(c: ChallengeSpec): JSONObject {
        val o = JSONObject()
        o.put("type", c.typeId)
        when (c) {
            is ChallengeSpec.Light -> o.put("lux", c.lux)
            is ChallengeSpec.Barcode -> {
                o.put("value", c.value)
                o.put("format", c.format)
                o.put("label", c.label)
            }
            is ChallengeSpec.PhotoSpot -> {
                o.put("picture", c.picture)
                o.put("label", c.label)
            }
            is ChallengeSpec.Maths -> {
                o.put("difficulty", c.difficulty.id)
                o.put("count", c.count)
            }
            is ChallengeSpec.Typing -> {
                o.put("difficulty", c.difficulty.id)
                o.put("count", c.count)
            }
            is ChallengeSpec.Quiz -> {
                o.put("subjects", JSONArray(c.subjects.sorted().map { it.id }))
                o.put("count", c.count)
            }
            is ChallengeSpec.Memory -> {
                o.put("level", c.level.id)
                o.put("count", c.count)
            }
            is ChallengeSpec.Targets -> o.put("count", c.count)
            is ChallengeSpec.Steps -> o.put("count", c.count)
            is ChallengeSpec.Shake -> o.put("count", c.count)
            is ChallengeSpec.Squats -> o.put("count", c.count)
            is ChallengeSpec.FindIt -> {
                o.put("items", JSONArray(c.items.sorted().map { it.id }))
                o.put("count", c.count)
            }
        }
        return o
    }

    fun read(o: JSONObject): ChallengeSpec? = when (o.optString("type")) {
        ChallengeSpec.Light.TYPE -> ChallengeSpec.Light(o.optInt("lux", 120).coerceIn(ChallengeSpec.Light.RANGE))
        ChallengeSpec.Barcode.TYPE -> ChallengeSpec.Barcode(
            value = o.optString("value", ""),
            format = o.optString("format", ""),
            label = o.optString("label", "")
        ).takeIf { it.value.isNotBlank() }
        ChallengeSpec.PhotoSpot.TYPE -> ChallengeSpec.PhotoSpot(
            picture = o.optString("picture", ""),
            label = o.optString("label", "")
        ).takeIf { it.picture.isNotBlank() }
        ChallengeSpec.Maths.TYPE -> ChallengeSpec.Maths(
            difficulty = MathDifficulty.from(o.optString("difficulty")),
            count = o.optInt("count", 3).coerceIn(1, 20)
        )
        ChallengeSpec.Typing.TYPE -> ChallengeSpec.Typing(
            difficulty = TypingDifficulty.from(o.optString("difficulty")),
            count = o.optInt("count", 1).coerceIn(1, 10)
        )
        ChallengeSpec.Quiz.TYPE -> ChallengeSpec.Quiz(
            subjects = ids(o, "subjects").mapNotNull { Subject.from(it) }.toSet().ifEmpty { Subject.values().toSet() },
            count = o.optInt("count", 2).coerceIn(ChallengeSpec.Quiz.RANGE)
        )
        ChallengeSpec.Memory.TYPE -> ChallengeSpec.Memory(
            level = MemoryLevel.from(o.optString("level")),
            count = o.optInt("count", 3).coerceIn(ChallengeSpec.Memory.RANGE)
        )
        ChallengeSpec.Targets.TYPE -> ChallengeSpec.Targets(o.optInt("count", 3).coerceIn(ChallengeSpec.Targets.RANGE))
        ChallengeSpec.Steps.TYPE -> ChallengeSpec.Steps(o.optInt("count", 30).coerceIn(ChallengeSpec.Steps.RANGE))
        ChallengeSpec.Shake.TYPE -> ChallengeSpec.Shake(o.optInt("count", 40).coerceIn(ChallengeSpec.Shake.RANGE))
        ChallengeSpec.Squats.TYPE -> ChallengeSpec.Squats(o.optInt("count", 15).coerceIn(ChallengeSpec.Squats.RANGE))
        ChallengeSpec.FindIt.TYPE -> ids(o, "items").mapNotNull { Item.from(it) }.toSet().ifEmpty { Item.USUAL }.let {
            ChallengeSpec.FindIt(it, o.optInt("count", 1).coerceIn(ChallengeSpec.FindIt.RANGE).coerceAtMost(it.size))
        }
        else -> null
    }

    private fun ids(o: JSONObject, name: String): List<String> {
        val list = o.optJSONArray(name) ?: return emptyList()
        return List(list.length()) { list.optString(it) }
    }
}
