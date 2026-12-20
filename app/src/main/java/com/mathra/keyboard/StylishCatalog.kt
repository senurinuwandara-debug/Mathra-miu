package com.mathra.keyboard

data class SymbolCollection(
    val id: String,
    val title: String,
    val icon: String,
    val symbols: List<String>,
    val combos: List<String>
)

data class TemplateCollection(
    val id: String,
    val title: String,
    val icon: String,
    val isSinhala: Boolean = false,
    val items: List<String>
)

object StylishCatalog {

    val symbolCollections: List<SymbolCollection> = listOf(
        SymbolCollection(
            id = "hearts",
            title = "Hearts",
            icon = "♡",
            symbols = listOf("♡", "♥", "❤", "❥", "❣", "❦", "❧", "დ", "ღ", "♡", "💗", "💖", "💓", "💞", "💕", "💘", "🤍", "🖤", "💜", "🩷"),
            combos = listOf("♡₊˚・", "・˚₊♡", "ʚ♡ɞ", "♥ ── ♥", "ପ(๑•ᴗ•๑)ଓ ♡")
        ),
        SymbolCollection(
            id = "stars",
            title = "Stars",
            icon = "✦",
            symbols = listOf("✦", "✧", "★", "☆", "✩", "✪", "✫", "✬", "✭", "✮", "✯", "✰", "✶", "✷", "✸", "✹", "✺", "⋆", "˚", "✨"),
            combos = listOf("✦•··········•✦", "˚₊· ͟͟͞͞➳❥", "⋆⁺₊⋆ ☾⋆⁺₊⋆", "✧･ﾟ: *✧･ﾟ:*", "★·.·´¯`·.·★")
        ),
        SymbolCollection(
            id = "flowers",
            title = "Flowers",
            icon = "✿",
            symbols = listOf("✿", "❀", "❁", "❃", "✾", "✽", "✼", "✻", "⁕", "⚘", "ꕤ", "ꕥ", "🌸", "🌺", "🌷", "🌼", "🌹", "🌻", "🪷", "🍀"),
            combos = listOf("✿°•∘ɷ∘•°✿", "❀•°•════•°•❀", "˚₊· ͟͟͞͞🌸", "༆ ✿ ༆", "🌷·˚ ༘ ┊͙")
        ),
        SymbolCollection(
            id = "crowns",
            title = "Crowns",
            icon = "♛",
            symbols = listOf("♛", "♚", "♕", "♔", "👑", "⚜", "༆", "☬", "𓋹", "༒", "亗", "乂", "ッ", "ツ", "༊", "۞"),
            combos = listOf("♛ ── ♛", "👑 ✦", "꧁♛꧂", "亗『 』亗", "♔·.·´¯`·.·♔")
        ),
        SymbolCollection(
            id = "arrows",
            title = "Arrows",
            icon = "➤",
            symbols = listOf("➤", "➜", "➔", "➞", "➝", "→", "←", "↑", "↓", "↗", "↘", "↙", "↖", "»", "«", "▸", "◂", "▶", "◀", "➢", "➳", "➴", "➵"),
            combos = listOf("➤ ──", "»───»", "«« ── »»", "→・→", "➳❥")
        ),
        SymbolCollection(
            id = "lines",
            title = "Lines",
            icon = "─",
            symbols = listOf("─", "━", "═", "┈", "┉", "┄", "┅", "▬", "▪", "▫", "•", "·", "⋅", "⋮", "⋯", "෴", "﹏", "〰"),
            combos = listOf(
                "╭┈── ✦ ──┈╮",
                "╰┈── ✦ ──┈╯",
                "•·················•",
                "════════ ✦ ════════",
                "─── ⋆⋅☆⋅⋆ ───",
                "෴ ── ✿ ── ෴"
            )
        ),
        SymbolCollection(
            id = "brackets",
            title = "Brackets",
            icon = "『』",
            symbols = listOf("『", "』", "「", "」", "〖", "〗", "【", "】", "〔", "〕", "《", "》", "〈", "〉", "꧁", "꧂", "༺", "༻", "⦅", "⦆"),
            combos = listOf("『 』", "「 」", "〖 〗", "【 】", "꧁༺ ༻꧂", "《 ✦ 》")
        ),
        SymbolCollection(
            id = "cute",
            title = "Cute Symbols",
            icon = "୨୧",
            symbols = listOf("୨୧", "૮₍", "₎ა", "♡", "ᰔ", "ᡣ𐭩", "🧸", "🎀", "☁️", "🍓", "🧋", "🧁", "🌙", "🦋", "🐰", "🐻", "🐾", "🫧", "🍭", "🌷"),
            combos = listOf("୨୧ ── ୨୧", "🧸˚₊‧ ‧₊˚🧸", "૮₍´˶• . • ⑅ ₎ა", "☁️⁺₊ ₊⁺☁️", "⋆ ˚｡⋆୨୧˚")
        ),
        SymbolCollection(
            id = "luxury",
            title = "Luxury Symbols",
            icon = "◆",
            symbols = listOf("◆", "◇", "◈", "❖", "◊", "✦", "✧", "⬩", "⬪", "⟡", "⟠", "⚜", "♔", "♕", "—", "–", "°", "※", "💎", "✨"),
            combos = listOf("◆ ─── ◆", "— ✧ —", "❖ ── ❖", "⟡ ✦ ⟡", "◊ ──────── ◊")
        ),
        SymbolCollection(
            id = "gaming",
            title = "Gaming Symbols",
            icon = "亗",
            symbols = listOf("亗", "乡", "×", "メ", "〆", "Ø", "Δ", "Ω", "⚡", "🔥", "🎯", "🏆", "🎮", "💀", "⚔️", "🛡️", "ᥫ᭡", "ツ", "乂", "彡"),
            combos = listOf("亗『 』亗", "×͜×", "乡 ✦ 乡", "⚡〖 〗⚡", "ツ ━━▶", "メ ── メ")
        ),
        SymbolCollection(
            id = "love",
            title = "Love Symbols",
            icon = "❣",
            symbols = listOf("❣", "❥", "❦", "❧", "♥", "♡", "დ", "ღ", "ෆ", "ಌ", "💌", "💐", "💍", "🌹", "🫂", "🫶", "💞", "💓", "💋", "🕊️"),
            combos = listOf("ෆ ── ෆ", "♡·˚ ༘ 💌", "ღ Forever ღ", "💞 ✦ 💞", "❥ Always You")
        ),
        SymbolCollection(
            id = "social",
            title = "Social Decorations",
            icon = "┊",
            symbols = listOf("┊", "⋮", "▸", "▪", "▫", "⊙", "◉", "◎", "◌", "○", "●", "✓", "✔", "✦", "📍", "🎧", "📸", "✨", "🌿", "☕"),
            combos = listOf(
                "╭─ ✦ About Me",
                "┊ 📍 Sri Lanka",
                "┊ ☕ Coffee & Code",
                "╰─ ✧ DM open",
                "▸ Follow for more ✦",
                "〔 ✨ Link in bio 〕"
            )
        )
    )

    val templateCollections: List<TemplateCollection> = listOf(
        TemplateCollection(
            id = "tiktok_bios",
            title = "TikTok Bios",
            icon = "♪",
            items = listOf(
                "✦ Creating tiny moments with big smiles ✦\n┊ Daily clips • Good energy only",
                "୨୧ ᴄᴏᴢʏ ᴠɪʙᴇs & ʟᴀᴛᴇ-ɴɪɢʜᴛ ᴍᴜsɪᴄ ୨୧\n➤ Follow for part 2 ✨",
                "『 𝐒𝐦𝐚𝐥𝐥 𝐜𝐫𝐞𝐚𝐭𝐨𝐫, 𝐛𝐢𝐠 𝐝𝐫𝐞𝐚𝐦𝐬 』\n🎬 New video every Friday",
                "🧸 Soft aesthetic • Simple life • Real smiles ☁️"
            )
        ),
        TemplateCollection(
            id = "instagram_bios",
            title = "Instagram Bios",
            icon = "◎",
            items = listOf(
                "╭┈── ✦ ──┈╮\n  𝑠𝑖𝑚𝑝𝑙𝑒 𝑗𝑜𝑦𝑠 & 𝑤𝑎𝑟𝑚 𝑐𝑜𝑓𝑓𝑒𝑒\n  📍 Colombo · 🌿 Kindness\n╰┈── ✦ ──┈╯",
                "◆ ᴄʜᴀsɪɴɢ sᴜɴsᴇᴛs & ɴᴇᴡ sᴛᴏʀɪᴇs ◆\n┊ 📸 Visual diary\n┊ 🎶 Lo-fi soul",
                "✿ 𝐋𝐢𝐯𝐢𝐧𝐠 𝐢𝐧 𝐬𝐨𝐟𝐭 𝐥𝐢𝐠𝐡𝐭 ✿\n♡ Be gentle with your pace",
                "— ✧ 𝐌𝐢𝐧𝐢𝐦𝐚𝐥 𝐦𝐢𝐧𝐝 • 𝐆𝐫𝐚𝐭𝐞𝐟𝐮𝐥 𝐡𝐞𝐚𝐫𝐭 ✧ —"
            )
        ),
        TemplateCollection(
            id = "facebook_bios",
            title = "Facebook Bios",
            icon = "f",
            items = listOf(
                "★ Grateful for today, hopeful for tomorrow ★\nFamily • Music • Weekend drives",
                "『 Just someone who loves good tea, honest friends & calm evenings 』",
                "✦ Work quietly, stay kind, let good days speak ✦",
                "♥ Making memories worth looking back on ♥"
            )
        ),
        TemplateCollection(
            id = "whatsapp_status",
            title = "WhatsApp Status",
            icon = "◉",
            items = listOf(
                "☁️⁺₊ Protecting my peace & enjoying slow mornings ₊⁺☁️",
                "✦ Less noise, more real conversations ✦",
                "🎧 Headphones on, worries off.",
                "─── ⋆⋅☆⋅⋆ ───\nStill learning, still growing."
            )
        ),
        TemplateCollection(
            id = "love_messages",
            title = "Love Messages",
            icon = "♡",
            items = listOf(
                "♡ You make ordinary days feel warm and bright ♡",
                "💗‧₊˚ Every little laugh with you is my favorite memory ˚₊‧💗",
                "ღ No matter how busy the day gets, my calmest place is you ღ",
                "💌 Sending you a quiet hug and a thousand smiles today."
            )
        ),
        TemplateCollection(
            id = "friendship_messages",
            title = "Friendship Messages",
            icon = "★",
            items = listOf(
                "✦ Real friends turn bad days into inside jokes ✦",
                "Thank you for always listening without judgment 🤍",
                "『 Same team, every season 』 ★",
                "Cheers to late talks, iced coffee, and endless laughs!"
            )
        ),
        TemplateCollection(
            id = "gaming_names",
            title = "Gaming Names",
            icon = "亗",
            items = listOf(
                "亗『 𝐒𝐡𝐚𝐝𝐨𝐰𝐏𝐮𝐥𝐬𝐞 』亗",
                "×͜× 𝐍𝐢𝐠𝐡𝐭𝐒𝐭𝐫𝐢𝐤𝐞𝐫 ×͜×",
                "乡 𝕮𝖞𝖇𝖊𝖗𝖀𝖔𝖑𝖋 乡",
                "⚡〖 𝙽𝚎𝚘𝚗𝚅𝚎𝚡 〗⚡",
                "♛ 𝔸𝕡𝕖𝕩𝕃𝕦𝕟𝕒 ♛"
            )
        ),
        TemplateCollection(
            id = "stylish_usernames",
            title = "Stylish Usernames",
            icon = "✧",
            items = listOf(
                "✧ 𝓂𝒾𝓃𝓉.𝒸𝓁𝑜𝓊𝒹 ✧",
                "『 𝐯𝐞𝐥𝐯𝐞𝐭.𝐬𝐤𝐲 』",
                "୨୧ 𝑝𝑒𝑎𝑐ℎ.𝑛𝑜𝑡𝑒𝑠 ୨୧",
                "◆ ɴᴏᴠᴀ.ꜱᴛᴜᴅɪᴏ ◆",
                "☁️ 𝑙𝑢𝑛𝑎.𝑑𝑟𝑖𝑓𝑡"
            )
        ),
        TemplateCollection(
            id = "birthday_wishes",
            title = "Birthday Wishes",
            icon = "✿",
            items = listOf(
                "✨ Happy Birthday! Wishing you bright mornings, good health & sweet surprises all year ✨",
                "🎉╭── ✦ ──╮\n  Cheers to a brand-new chapter!\n  Keep shining brightly.\n╰── ✦ ──╯",
                "🌸 සුභ උපන්දිනයක් වේවා! සතුට, නිරෝගීභාවය සහ සාර්ථකත්වය සැමදා පතමි. 🌸",
                "🧸 Warmest birthday hugs to one of the kindest souls I know!"
            )
        ),
        TemplateCollection(
            id = "sinhala_quotes",
            title = "Sinhala Quotes",
            icon = "෴",
            isSinhala = true,
            items = listOf(
                "෴ සිනහවකින් දවස අරඹන්න — සතුට ළඟම ඇත ෴",
                "✿ ༆ නිහඬතාවයත් සමහර වෙලාවට ලස්සනම පිළිතුරයි ༆ ✿",
                "╭── ❀ ──╮\n  කුඩා පියවරක් වුණත්\n  සෑම දිනකම ඉදිරියට යන්න.\n╰── ❀ ──╯",
                "💗‧₊˚ හදවතේ සතුට තිබුණාම මුළු ලෝකෙම ලස්සනයි ˚₊‧💗",
                "✦ කාලය වටිනවා • සැබෑ මිතුරන් රැකගන්න • හොඳට හිනාවෙන්න ✦",
                "🧸✨ ආයුබෝවන්! ඔබට සුභ සහ සාමකාමී දවසක් වේවා ✨🧸"
            )
        )
    )

    fun searchSymbols(query: String): List<SymbolCollection> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return symbolCollections
        return symbolCollections.filter { col ->
            col.title.lowercase().contains(q) ||
                col.symbols.any { it.contains(q) } ||
                col.combos.any { it.lowercase().contains(q) }
        }
    }

    fun searchTemplates(query: String, collectionId: String?): List<TemplateCollection> {
        val q = query.trim().lowercase()
        return templateCollections.mapNotNull { col ->
            if (collectionId != null && col.id != collectionId) return@mapNotNull null
            if (q.isEmpty()) {
                col
            } else if (col.title.lowercase().contains(q)) {
                col
            } else {
                val matched = col.items.filter { it.lowercase().contains(q) }
                if (matched.isEmpty()) null else col.copy(items = matched)
            }
        }
    }
}
