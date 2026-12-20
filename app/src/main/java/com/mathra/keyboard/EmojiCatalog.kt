package com.mathra.keyboard

data class EmojiEntry(
    val char: String,
    val keywords: String,
    val supportsSkinTone: Boolean = false
)

data class EmojiCategoryFull(
    val id: String,
    val icon: String,
    val title: String,
    val emojis: List<EmojiEntry>
)

data class EmojiCombo(
    val label: String,
    val combo: String,
    val keywords: String
)

/**
 * Full on-device Emoji catalog supporting:
 * - 10 rich categories (plus virtual Recent / Frequent / Favorites tabs in the panel)
 * - Keyword search (English & basic Sinhala hints)
 * - Fitzpatrick skin-tone modifiers for human/hand emojis
 * - Emoji combinations
 * - Instant word-to-emoji suggestions
 */
object EmojiCatalog {

    val categories: List<EmojiCategoryFull> = listOf(
        EmojiCategoryFull(
            id = "teddy",
            icon = "🧸",
            title = "Teddy",
            emojis = listOf(
                EmojiEntry("🧸", "teddy bear cute mathra toy plush"),
                EmojiEntry("🐻", "bear animal cute brown"),
                EmojiEntry("🐻‍❄️", "polar bear white snow cute"),
                EmojiEntry("🍯", "honey sweet jar teddy"),
                EmojiEntry("🎀", "ribbon bow pink cute gift"),
                EmojiEntry("🌸", "cherry blossom flower pink cute"),
                EmojiEntry("🌷", "tulip flower spring pink"),
                EmojiEntry("🌼", "daisy flower yellow happy"),
                EmojiEntry("🧁", "cupcake sweet dessert party"),
                EmojiEntry("🍪", "cookie snack sweet"),
                EmojiEntry("🍰", "cake slice dessert birthday"),
                EmojiEntry("🥞", "pancake breakfast sweet"),
                EmojiEntry("☕", "coffee tea warm morning"),
                EmojiEntry("🍵", "tea matcha cup warm"),
                EmojiEntry("🍓", "strawberry fruit pink sweet"),
                EmojiEntry("☁️", "cloud soft sky dream"),
                EmojiEntry("✨", "sparkle shine magic glow"),
                EmojiEntry("🐾", "paw prints cute animal"),
                EmojiEntry("🦋", "butterfly wing cute nature"),
                EmojiEntry("🐝", "bee honey cute yellow"),
                EmojiEntry("🌙", "moon night sleep dream"),
                EmojiEntry("⭐", "star shiny night"),
                EmojiEntry("🍭", "lollipop candy sweet"),
                EmojiEntry("🎈", "balloon party birthday")
            )
        ),
        EmojiCategoryFull(
            id = "smileys",
            icon = "😊",
            title = "Faces",
            emojis = listOf(
                EmojiEntry("😀", "grin happy smile joy"),
                EmojiEntry("😃", "smile happy grin"),
                EmojiEntry("😄", "laugh happy smile"),
                EmojiEntry("😁", "beam teeth grin"),
                EmojiEntry("😆", "laugh funny xd"),
                EmojiEntry("😅", "sweat nervous smile"),
                EmojiEntry("😂", "lol laugh crying funny"),
                EmojiEntry("🤣", "rofl laugh floor funny"),
                EmojiEntry("😊", "blush happy warm smile"),
                EmojiEntry("😇", "angel halo innocent good"),
                EmojiEntry("🙂", "slight smile ok"),
                EmojiEntry("🙃", "upside down silly"),
                EmojiEntry("😉", "wink flirt playful"),
                EmojiEntry("😌", "relieved calm peace"),
                EmojiEntry("😍", "heart eyes love crush"),
                EmojiEntry("🥰", "love hearts smiling adorable"),
                EmojiEntry("😘", "kiss heart love"),
                EmojiEntry("😋", "yum delicious food"),
                EmojiEntry("😎", "cool sunglasses awesome"),
                EmojiEntry("🤩", "star eyes wow excited"),
                EmojiEntry("🥳", "party birthday celebrate"),
                EmojiEntry("😏", "smirk playful"),
                EmojiEntry("🤔", "think hmm question"),
                EmojiEntry("😴", "sleep tired zzz night"),
                EmojiEntry("🥺", "pleading cute puppy eyes"),
                EmojiEntry("😢", "sad cry tear"),
                EmojiEntry("😭", "sob crying loud sad"),
                EmojiEntry("😤", "hmph angry proud"),
                EmojiEntry("😮", "wow surprised gasp"),
                EmojiEntry("🤗", "hug warm cuddle"),
                EmojiEntry("🤫", "shh quiet secret"),
                EmojiEntry("🤭", "giggle oops blush")
            )
        ),
        EmojiCategoryFull(
            id = "hearts",
            icon = "❤️",
            title = "Hearts",
            emojis = listOf(
                EmojiEntry("❤️", "red heart love adarei ආදර"),
                EmojiEntry("🩷", "pink heart cute love"),
                EmojiEntry("🧡", "orange heart warm love"),
                EmojiEntry("💛", "yellow heart friendship happy"),
                EmojiEntry("💚", "green heart nature peace"),
                EmojiEntry("💙", "blue heart calm trust"),
                EmojiEntry("💜", "purple heart dream magic"),
                EmojiEntry("🤎", "brown heart teddy coffee"),
                EmojiEntry("🖤", "black heart dark aesthetic"),
                EmojiEntry("🤍", "white heart pure peace"),
                EmojiEntry("💕", "two hearts love pink"),
                EmojiEntry("💖", "sparkling heart love"),
                EmojiEntry("💗", "growing heart love"),
                EmojiEntry("💓", "beating heart love"),
                EmojiEntry("💞", "revolving hearts love"),
                EmojiEntry("💘", "arrow heart cupid"),
                EmojiEntry("💝", "gift heart ribbon"),
                EmojiEntry("💌", "love letter mail heart"),
                EmojiEntry("💋", "kiss lips love"),
                EmojiEntry("🫂", "hug embrace care"),
                EmojiEntry("💔", "broken heart sad"),
                EmojiEntry("❣️", "heart exclamation"),
                EmojiEntry("💟", "heart decoration"),
                EmojiEntry("🌹", "rose flower love red")
            )
        ),
        EmojiCategoryFull(
            id = "gestures",
            icon = "👋",
            title = "Hands",
            emojis = listOf(
                EmojiEntry("👋", "wave hi hello bye ayubowan", true),
                EmojiEntry("👍", "thumbs up ok yes good like", true),
                EmojiEntry("👎", "thumbs down no bad dislike", true),
                EmojiEntry("👏", "clap applause bravo", true),
                EmojiEntry("🙌", "hands up celebrate yay", true),
                EmojiEntry("🙏", "pray please thank you ayubowan ආයුබෝවන්", true),
                EmojiEntry("🤝", "handshake deal friend"),
                EmojiEntry("✌️", "peace victory two", true),
                EmojiEntry("🤞", "fingers crossed luck hope", true),
                EmojiEntry("👌", "ok perfect nice", true),
                EmojiEntry("🤌", "chef kiss italian", true),
                EmojiEntry("💪", "muscle strong power gym", true),
                EmojiEntry("🫶", "heart hands love cute", true),
                EmojiEntry("🤟", "love you rock hand", true),
                EmojiEntry("🤙", "call me shaka chill", true),
                EmojiEntry("👈", "point left", true),
                EmojiEntry("👉", "point right", true),
                EmojiEntry("👆", "point up", true),
                EmojiEntry("👇", "point down", true),
                EmojiEntry("☝️", "one point up idea", true),
                EmojiEntry("✋", "stop high five hand", true),
                EmojiEntry("✍️", "write pen note", true),
                EmojiEntry("🤗", "hug open hands"),
                EmojiEntry("🥹", "holding back tears proud")
            )
        ),
        EmojiCategoryFull(
            id = "food",
            icon = "🍕",
            title = "Food",
            emojis = listOf(
                EmojiEntry("🍕", "pizza food cheese"),
                EmojiEntry("🍔", "burger fast food"),
                EmojiEntry("🍟", "fries snack"),
                EmojiEntry("🍜", "noodles soup ramen"),
                EmojiEntry("🍛", "curry rice sri lanka food"),
                EmojiEntry("🍚", "rice meal"),
                EmojiEntry("🍩", "donut sweet dessert"),
                EmojiEntry("🍫", "chocolate candy sweet"),
                EmojiEntry("🍦", "ice cream cone sweet"),
                EmojiEntry("🥤", "drink soda juice"),
                EmojiEntry("🧋", "boba bubble tea"),
                EmojiEntry("🍎", "apple fruit red"),
                EmojiEntry("🥭", "mango fruit tropical"),
                EmojiEntry("🍌", "banana fruit"),
                EmojiEntry("🥥", "coconut tropical sri lanka"),
                EmojiEntry("🍿", "popcorn movie snack"),
                EmojiEntry("🥗", "salad healthy"),
                EmojiEntry("🥐", "croissant bakery")
            )
        ),
        EmojiCategoryFull(
            id = "nature",
            icon = "🌺",
            title = "Nature",
            emojis = listOf(
                EmojiEntry("🌺", "hibiscus flower tropical"),
                EmojiEntry("🌻", "sunflower yellow happy"),
                EmojiEntry("🌿", "leaf plant green nature"),
                EmojiEntry("🍀", "clover lucky green"),
                EmojiEntry("🌴", "palm tree beach sri lanka"),
                EmojiEntry("🌈", "rainbow color sky"),
                EmojiEntry("☀️", "sun sunny morning hot"),
                EmojiEntry("🌤️", "partly sunny weather"),
                EmojiEntry("🌧️", "rain cloud weather"),
                EmojiEntry("❄️", "snow winter cold"),
                EmojiEntry("🌊", "ocean wave sea beach"),
                EmojiEntry("🔥", "fire hot lit awesome"),
                EmojiEntry("⚡", "lightning fast energy"),
                EmojiEntry("💫", "dizzy star sparkle"),
                EmojiEntry("🌟", "glowing star night"),
                EmojiEntry("🪐", "planet galaxy space")
            )
        ),
        EmojiCategoryFull(
            id = "fun",
            icon = "🎮",
            title = "Fun",
            emojis = listOf(
                EmojiEntry("🎮", "game gaming controller play"),
                EmojiEntry("🎧", "headphones music audio"),
                EmojiEntry("🎵", "music note song"),
                EmojiEntry("🎶", "music notes melody"),
                EmojiEntry("🎬", "movie film cinema"),
                EmojiEntry("📸", "camera photo picture"),
                EmojiEntry("🎨", "art paint creative"),
                EmojiEntry("🏆", "trophy win champion"),
                EmojiEntry("🎉", "party confetti celebrate"),
                EmojiEntry("🎊", "confetti ball party"),
                EmojiEntry("🎁", "gift present birthday"),
                EmojiEntry("⚽", "soccer football sport"),
                EmojiEntry("🏏", "cricket bat ball sri lanka"),
                EmojiEntry("🚀", "rocket launch fast"),
                EmojiEntry("✈️", "airplane travel trip"),
                EmojiEntry("🏖️", "beach vacation sun")
            )
        ),
        EmojiCategoryFull(
            id = "symbols",
            icon = "💯",
            title = "Symbols",
            emojis = listOf(
                EmojiEntry("🇱🇰", "sri lanka flag colombo kandy galle ශ්‍රී"),
                EmojiEntry("💯", "hundred perfect 100"),
                EmojiEntry("✅", "check done yes ok"),
                EmojiEntry("❗", "exclamation alert important"),
                EmojiEntry("❓", "question ask help"),
                EmojiEntry("💬", "speech chat message"),
                EmojiEntry("📱", "phone mobile app"),
                EmojiEntry("💡", "idea light bulb smart"),
                EmojiEntry("📌", "pin save remember"),
                EmojiEntry("🔔", "bell notify alert"),
                EmojiEntry("👑", "crown royal king queen"),
                EmojiEntry("💎", "diamond gem luxury"),
                EmojiEntry("🕊️", "dove peace bird"),
                EmojiEntry("♾️", "infinity forever love"),
                EmojiEntry("➕", "plus add"),
                EmojiEntry("⭐", "star favorite")
            )
        )
    )

    val combinations: List<EmojiCombo> = listOf(
        EmojiCombo("Teddy Hug", "🧸💛🤗", "teddy hug cute"),
        EmojiCombo("Morning", "☀️☕🌸", "morning coffee hello"),
        EmojiCombo("Love You", "❤️✨🥰", "love heart cute"),
        EmojiCombo("Ayubowan", "🙏🌸🇱🇰", "ayubowan sri lanka hello"),
        EmojiCombo("Happy Bday", "🥳🎂🎈🎉", "birthday party happy"),
        EmojiCombo("Good Night", "🌙✨🧸💤", "night sleep dream"),
        EmojiCombo("Gaming GG", "🎮🔥🏆", "gaming win gg"),
        EmojiCombo("Sweet Treat", "🧁🍓🎀", "cake cute pink"),
        EmojiCombo("Bestie", "🫶💕✨", "friend bestie love"),
        EmojiCombo("Congrats", "👏🎊🌟", "congrats bravo yay")
    )

    private val wordToEmojiMap: Map<String, List<String>> = mapOf(
        "love" to listOf("❤️", "🥰", "💕"),
        "happy" to listOf("😊", "✨", "🥳"),
        "sad" to listOf("😢", "🥺", "🫂"),
        "thanks" to listOf("🙏", "😊", "💛"),
        "thank" to listOf("🙏", "✨", "❤️"),
        "morning" to listOf("☀️", "☕", "🌸"),
        "night" to listOf("🌙", "✨", "😴"),
        "birthday" to listOf("🎂", "🎉", "🎈"),
        "party" to listOf("🥳", "🎉", "🎊"),
        "fire" to listOf("🔥", "💯", "⚡"),
        "cool" to listOf("😎", "🔥", "👌"),
        "cute" to listOf("🧸", "🥺", "🌸"),
        "teddy" to listOf("🧸", "🍯", "💛"),
        "coffee" to listOf("☕", "🤎", "✨"),
        "tea" to listOf("🍵", "☕", "🌿"),
        "food" to listOf("🍕", "🍔", "😋"),
        "music" to listOf("🎵", "🎧", "🎶"),
        "game" to listOf("🎮", "🔥", "🏆"),
        "sri" to listOf("🇱🇰", "🌴", "🙏"),
        "lanka" to listOf("🇱🇰", "🌴", "🌺"),
        "hello" to listOf("👋", "😊", "🙏"),
        "hi" to listOf("👋", "😊", "✨"),
        "yes" to listOf("👍", "✅", "💯"),
        "no" to listOf("👎", "😅", "🙈"),
        "laugh" to listOf("😂", "🤣", "😆"),
        "lol" to listOf("😂", "🤣", "💀"),
        "ආයුබෝවන්" to listOf("🙏", "🌸", "🇱🇰"),
        "ආදරෙයි" to listOf("❤️", "🥰", "💗"),
        "ස්තූතියි" to listOf("🙏", "💛", "✨"),
        "සුභ" to listOf("✨", "🌸", "☀️"),
        "ලස්සනයි" to listOf("🌸", "✨", "😍")
    )

    private val skinToneCapableSet: Set<String> = categories
        .flatMap { it.emojis }
        .filter { it.supportsSkinTone }
        .map { it.char }
        .toSet()

    fun applySkinTone(baseEmoji: String, tone: EmojiSkinTone): String {
        if (tone == EmojiSkinTone.DEFAULT || baseEmoji !in skinToneCapableSet) return baseEmoji
        return baseEmoji.replace("\uFE0F", "") + tone.modifier
    }

    fun search(query: String, skinTone: EmojiSkinTone = EmojiSkinTone.DEFAULT): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return categories
            .flatMap { it.emojis }
            .filter { it.keywords.contains(q) || it.char == q }
            .map { if (it.supportsSkinTone) applySkinTone(it.char, skinTone) else it.char }
            .distinct()
            .take(48)
    }

    fun suggestForWord(word: String): List<String> {
        if (word.isBlank()) return emptyList()
        val key = word.trim().lowercase()
        wordToEmojiMap[key]?.let { return it }
        return if (key.length >= 3) {
            categories.flatMap { it.emojis }
                .filter { entry ->
                    entry.keywords.split(' ').any { it.startsWith(key) }
                }
                .map { it.char }
                .distinct()
                .take(3)
        } else {
            emptyList()
        }
    }

    fun allEntriesForCategory(id: String, skinTone: EmojiSkinTone): List<String> {
        val cat = categories.firstOrNull { it.id == id } ?: return emptyList()
        return cat.emojis.map { entry ->
            if (entry.supportsSkinTone) applySkinTone(entry.char, skinTone) else entry.char
        }
    }
}
