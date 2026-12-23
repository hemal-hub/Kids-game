package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblePink
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SunGold
import com.example.ui.theme.TangerinePlay

enum class AppScreen {
    HOME,
    WORLD_SELECT,
    REWARDS,
    PARENT_SETTINGS,
    FRUIT_CATCHER,
    MATH_CHALLENGE,
    ANIMAL_QUIZ,
    ALPHABET_ADVENTURE,
    MEMORY_MATCH
}

enum class AgeMode(val label: String, val subtitle: String) {
    AGE_4_6("Ages 4–6", "Sprout Explorer"),
    AGE_7_10("Ages 7–10", "Star Adventurer")
}

enum class GameMode(
    val id: String,
    val title: String,
    val worldName: String,
    val tagline: String,
    val accent: Color,
    val darkAccent: Color,
    val screen: AppScreen
) {
    FRUIT_CATCHER(
        id = "fruit_catcher",
        title = "Fruit Catcher",
        worldName = "Sunny Orchard",
        tagline = "Catch yummy fruits!",
        accent = TangerinePlay,
        darkAccent = Color(0xFFD65414),
        screen = AppScreen.FRUIT_CATCHER
    ),
    MATH_CHALLENGE(
        id = "math_challenge",
        title = "Math Challenge",
        worldName = "Castle Garden",
        tagline = "Add & subtract fun!",
        accent = SkyBright,
        darkAccent = Color(0xFF137EC2),
        screen = AppScreen.MATH_CHALLENGE
    ),
    ANIMAL_QUIZ(
        id = "animal_quiz",
        title = "Animal Quiz",
        worldName = "Happy Meadow",
        tagline = "Hear silly sounds!",
        accent = MeadowGreen,
        darkAccent = Color(0xFF28A745),
        screen = AppScreen.ANIMAL_QUIZ
    ),
    ALPHABET_ADVENTURE(
        id = "alphabet_adventure",
        title = "Alphabet A–Z",
        worldName = "Storybook Sky",
        tagline = "Learn every letter!",
        accent = BerryPurple,
        darkAccent = Color(0xFF6E3DD1),
        screen = AppScreen.ALPHABET_ADVENTURE
    ),
    MEMORY_MATCH(
        id = "memory_match",
        title = "Memory Match",
        worldName = "Coral Reef",
        tagline = "Flip & match pairs!",
        accent = OceanTeal,
        darkAccent = Color(0xFF0E8F9C),
        screen = AppScreen.MEMORY_MATCH
    )
}

enum class MemoryDifficulty(val label: String, val columns: Int, val pairs: Int) {
    EASY("Easy", 4, 4),      // 4x2 = 8 cards
    MEDIUM("Medium", 4, 6),  // 4x3 = 12 cards
    HARD("Hard", 4, 8)       // 4x4 = 16 cards
}

enum class FruitKind(
    val displayName: String,
    val points: Int,
    val isRotten: Boolean = false,
    val isGolden: Boolean = false
) {
    APPLE("Apple", 10),
    BANANA("Banana", 10),
    ORANGE("Orange", 12),
    STRAWBERRY("Strawberry", 15),
    GRAPES("Grapes", 14),
    WATERMELON("Watermelon", 18),
    PEAR("Pear", 12),
    GOLDEN_STAR("Golden Starfruit", 35, isGolden = true),
    ROTTEN_APPLE("Rotten Apple", -15, isRotten = true),
    ROTTEN_BANANA("Yucky Banana", -15, isRotten = true)
}

enum class AnimalKind(
    val displayName: String,
    val soundWord: String,
    val promptEasy: String,
    val promptHard: String,
    val funFact: String,
    val soundPitchHz: Float,
    val soundPattern: String
) {
    CAT("Cat", "Meow!", "Which animal says Meow?", "Which furry pet purrs and says Meow?", "Cats love sunny naps and soft purrs!", 660f, "meow"),
    DOG("Dog", "Woof!", "Which animal says Woof?", "Which loyal friend wags its tail and barks?", "Dogs can smell things miles away!", 280f, "bark"),
    COW("Cow", "Moo!", "Which animal says Moo?", "Which farm friend gives milk and says Moo?", "Cows have best friends in their herd!", 185f, "moo"),
    LION("Lion", "Roar!", "Which animal says Roar?", "Which big cat is called king of the savanna?", "A lion's roar can be heard 5 miles away!", 140f, "roar"),
    DUCK("Duck", "Quack!", "Which animal says Quack?", "Which webbed-foot swimmer splashes and quacks?", "Ducks have waterproof feathers!", 520f, "quack"),
    FROG("Frog", "Ribbit!", "Which animal says Ribbit?", "Which green jumper lives near lily pads?", "Frogs absorb water through their skin!", 240f, "ribbit"),
    ELEPHANT("Elephant", "Trumpet!", "Which animal has a long trunk?", "Which gentle giant greets friends with a trumpet?", "Elephants are the largest land animals!", 210f, "trumpet"),
    PIG("Pig", "Oink!", "Which animal says Oink?", "Which rosy farm animal loves mud puddles?", "Pigs are super smart and love playing!", 340f, "oink"),
    SHEEP("Sheep", "Baa!", "Which fluffy animal says Baa?", "Which woolly friend grows cozy warm coats?", "Sheep remember friendly faces!", 430f, "baa"),
    OWL("Owl", "Hoot!", "Which bird says Hoot?", "Which night bird flies silently and hoots?", "Owls can turn their heads super far!", 390f, "hoot"),
    PANDA("Panda", "Munch!", "Which bear loves bamboo?", "Which black-and-white bear eats bamboo all day?", "Pandas spend hours munching crisp bamboo!", 310f, "munch"),
    MONKEY("Monkey", "Ooh-ooh!", "Which playful animal swings on trees?", "Which clever climber loves bananas and says Ooh-ooh?", "Monkeys use their tails like extra hands!", 610f, "monkey")
}

data class AlphabetEntry(
    val letter: Char,
    val word: String,
    val phonicsHint: String,
    val accent: Color
)

object AlphabetCatalog {
    val entries: List<AlphabetEntry> = listOf(
        AlphabetEntry('A', "Apple", "ah", Color(0xFFFF595E)),
        AlphabetEntry('B', "Ball", "buh", SkyBright),
        AlphabetEntry('C', "Cat", "kuh", TangerinePlay),
        AlphabetEntry('D', "Duck", "duh", SunGold),
        AlphabetEntry('E', "Elephant", "eh", BerryPurple),
        AlphabetEntry('F', "Fish", "fuh", OceanTeal),
        AlphabetEntry('G', "Grapes", "guh", Color(0xFF9B5DE5)),
        AlphabetEntry('H', "Heart", "huh", BubblePink),
        AlphabetEntry('I', "Ice Cream", "ih", Color(0xFFFF85A1)),
        AlphabetEntry('J', "Jelly", "juh", Color(0xFFFF7F51)),
        AlphabetEntry('K', "Kite", "kuh", Color(0xFF00BBF9)),
        AlphabetEntry('L', "Lion", "luh", Color(0xFFFFB703)),
        AlphabetEntry('M', "Moon", "muh", Color(0xFF6C63FF)),
        AlphabetEntry('N', "Nest", "nuh", Color(0xFF8D6E63)),
        AlphabetEntry('O', "Orange", "oh", TangerinePlay),
        AlphabetEntry('P', "Pear", "puh", MeadowGreen),
        AlphabetEntry('Q', "Queen", "kwuh", BerryPurple),
        AlphabetEntry('R', "Rainbow", "ruh", BubblePink),
        AlphabetEntry('S', "Sun", "suh", SunGold),
        AlphabetEntry('T', "Tree", "tuh", Color(0xFF2DC653)),
        AlphabetEntry('U', "Umbrella", "uh", SkyBright),
        AlphabetEntry('V', "Violin", "vuh", Color(0xFFB5651D)),
        AlphabetEntry('W', "Whale", "wuh", OceanTeal),
        AlphabetEntry('X', "Xylophone", "zuh", Color(0xFFFF6B6B)),
        AlphabetEntry('Y', "Yo-yo", "yuh", Color(0xFF4CC9F0)),
        AlphabetEntry('Z', "Zebra", "zuh", Color(0xFF3A506B))
    )
}

enum class CompanionId(
    val displayName: String,
    val title: String,
    val costCoins: Int,
    val primaryColor: Color,
    val accentColor: Color
) {
    SUNNY_BUNNY("Sunny", "Meadow Bunny", 0, Color(0xFFFFD8BE), BubblePink),
    PIP_PANDA("Pip", "Bamboo Panda", 60, Color(0xFF33415C), MeadowGreen),
    CAPTAIN_FOX("Finn", "Captain Fox", 110, Color(0xFFFF8A3D), SkyBright),
    BELLA_BEAR("Bella", "Honey Bear", 160, Color(0xFFB57C52), SunGold),
    ZIGGY_DINO("Ziggy", "Tiny Dino", 220, Color(0xFF4CD964), TangerinePlay),
    LUNA_OWL("Luna", "Starry Owl", 300, Color(0xFF8E63FF), SunGold)
}

enum class BadgeType(
    val title: String,
    val description: String,
    val color: Color
) {
    FIRST_STAR("First Star", "Finish your first fun game!", SunGold),
    FRUIT_HERO("Fruit Hero", "Score 100+ in Fruit Catcher", TangerinePlay),
    MATH_WHIZ("Math Whiz", "Earn 3 stars in Math Challenge", SkyBright),
    ANIMAL_FRIEND("Animal Pal", "Get a perfect Animal Quiz", MeadowGreen),
    ABC_EXPLORER("ABC Explorer", "Explore 10 letters A–Z", BerryPurple),
    MEMORY_MASTER("Memory Star", "Win a Memory Match round", OceanTeal),
    DAILY_STAR("Daily Hero", "Finish a Daily Adventure", BubblePink),
    COIN_COLLECTOR("Coin Saver", "Collect 150 shiny coins", Color(0xFFFFB703))
}

data class DailyChallengeSpec(
    val dateKey: String,
    val mode: GameMode,
    val title: String,
    val description: String,
    val targetCount: Int,
    val bonusCoins: Int
)

object PositiveFeedback {
    val praisePhrases = listOf(
        "Amazing!",
        "Great Job!",
        "You're a Superstar!",
        "Woohoo! Awesome!",
        "Fantastic!"
    )

    val retryPhrases = listOf(
        "Try Again!",
        "Almost there! Try Again!",
        "You've got this! Try Again!"
    )
}
