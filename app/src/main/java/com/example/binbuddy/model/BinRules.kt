package com.example.binbuddy.model

data class Step(val title: String, val detail: String)

data class BinRule(
    val keywords: List<String>,
    val itemName: String,
    val material: String,
    val category: String,
    val steps: List<Step>
)

data class SortResult(
    val itemName: String,
    val material: String,
    val category: String,
    val steps: List<Step>
)

object BinRules {

    // steps shown on the result screen
    private val rinseSteps = listOf(
        Step("Empty it completely", "Pour out any remaining liquid."),
        Step("Give it a quick rinse", "Keep food and liquids out of recycling."),
        Step("Check the cap rule", "Keep or remove it per local guidelines.")
    )
    private val paperSteps = listOf(
        Step("Keep it dry", "Wet or greasy paper can't be recycled."),
        Step("Flatten boxes", "Flat boxes save space in the bin."),
        Step("Remove tape and plastic", "Take off plastic windows and tape.")
    )
    private val glassSteps = listOf(
        Step("Empty and rinse", "Remove leftover food or liquid."),
        Step("Take off the lid", "Metal lids are recycled separately."),
        Step("Don't break it", "Broken glass is a danger to workers.")
    )
    private val metalSteps = listOf(
        Step("Empty and rinse", "Remove leftover food or drink."),
        Step("Leave the tab on", "Small tabs can stay attached."),
        Step("Don't crush aerosol cans", "Pressurized cans can be dangerous.")
    )
    private val compostSteps = listOf(
        Step("Remove stickers and ties", "Fruit stickers and twist ties aren't compostable."),
        Step("No plastic bags", "Use paper bags or compostable liners."),
        Step("Drain extra liquid", "Keeps the green bin clean.")
    )
    private val batterySteps = listOf(
        Step("Never put it in a bin", "Batteries can start fires in trucks."),
        Step("Tape the ends", "Cover the terminals with clear tape."),
        Step("Take it to a drop-off", "Many stores and depots collect them.")
    )
    private val electronicSteps = listOf(
        Step("Never put it in a bin", "Electronics contain metals and chemicals."),
        Step("Erase your data", "Factory-reset phones and computers first."),
        Step("Take it to an e-waste depot", "Many electronics stores take them back.")
    )
    private val hazardSteps = listOf(
        Step("Never put it in a bin", "It can leak chemicals or catch fire."),
        Step("Keep it in its container", "Close the lid tightly."),
        Step("Take it to a hazardous waste depot", "Check your city's drop-off days.")
    )
    private val garbageSteps = listOf(
        Step("Check for a recycling symbol", "Some versions of this item can be recycled."),
        Step("Bag it", "Put loose garbage in a bag."),
        Step("Choose reusable next time", "Less waste is the best option.")
    )

    // rules are checked from top to bottom
    private val rules = listOf(
        // Special drop-off first, because putting these in a bin is dangerous
        BinRule(
            listOf("Battery"),
            "Used battery",
            "Lithium / alkaline",
            BinCategory.SPECIAL,
            batterySteps
        ),
        BinRule(
            listOf("Mobile phone", "Cell phone", "Phone", "Smartphone"),
            "Old phone",
            "Electronics",
            BinCategory.SPECIAL,
            electronicSteps
        ),
        BinRule(
            listOf(
                "Computer",
                "Laptop",
                "Tablet computer",
                "Television",
                "Monitor",
                "Computer keyboard",
                "Keyboard",
                "Gadget",
                "Electronic device"
            ), "Electronics", "Mixed materials", BinCategory.SPECIAL, electronicSteps
        ),
        BinRule(
            listOf("Light bulb", "Lamp"),
            "Light bulb",
            "Glass and metal",
            BinCategory.SPECIAL,
            hazardSteps
        ),
        BinRule(
            listOf("Paint", "Aerosol", "Spray can", "Medicine", "Pill", "Syringe"),
            "Hazardous item",
            "Chemicals",
            BinCategory.SPECIAL,
            hazardSteps
        ),

        // Recycling
        BinRule(
            listOf(
                "Bottle", "Plastic bottle", "Water bottle", "Drink", "Juice", "Soft drink",
                "Bottled water", "Beverage"
            ),
            "Plastic bottle", "PET plastic", BinCategory.RECYCLING, rinseSteps
        ),
        // can or bottle
        BinRule(
            listOf("Tableware"),
            "Drink container",
            "Plastic, metal or glass",
            BinCategory.RECYCLING,
            rinseSteps
        ),
        BinRule(
            listOf("Tin can", "Can", "Aluminum can", "Beverage can", "Soda", "Tin"),
            "Metal can",
            "Aluminum / steel",
            BinCategory.RECYCLING,
            metalSteps
        ),
        BinRule(
            listOf("Jar", "Mason jar", "Wine bottle", "Beer bottle", "Glass bottle"),
            "Glass jar",
            "Glass",
            BinCategory.RECYCLING,
            glassSteps
        ),
        BinRule(
            listOf("Cardboard", "Box", "Carton", "Package", "Paper bag"),
            "Cardboard box",
            "Cardboard",
            BinCategory.RECYCLING,
            paperSteps
        ),
        BinRule(
            listOf("Paper", "Newspaper", "Envelope", "Magazine", "Book", "Document"),
            "Paper",
            "Paper",
            BinCategory.RECYCLING,
            paperSteps
        ),
        BinRule(
            listOf("Plastic", "Container", "Tupperware", "Yogurt"),
            "Plastic container",
            "Plastic #1-#7",
            BinCategory.RECYCLING,
            rinseSteps
        ),

        // Compost
        BinRule(
            listOf(
                "Fruit",
                "Apple",
                "Banana",
                "Orange",
                "Citrus",
                "Lemon",
                "Grape",
                "Berry",
                "Strawberry",
                "Pear"
            ), "Fruit scraps", "Food waste", BinCategory.COMPOST, compostSteps
        ),
        BinRule(
            listOf(
                "Vegetable",
                "Carrot",
                "Potato",
                "Lettuce",
                "Salad",
                "Tomato",
                "Leaf vegetable"
            ), "Vegetable scraps", "Food waste", BinCategory.COMPOST, compostSteps
        ),
        BinRule(
            listOf(
                "Food",
                "Bread",
                "Pizza",
                "Sandwich",
                "Meal",
                "Rice",
                "Pasta",
                "Meat",
                "Cheese",
                "Cookie",
                "Cake",
                "Baked goods",
                "Fast food",
                "Egg"
            ), "Food waste", "Food waste", BinCategory.COMPOST, compostSteps
        ),
        BinRule(
            listOf("Coffee", "Tea"),
            "Coffee grounds / tea",
            "Food waste",
            BinCategory.COMPOST,
            compostSteps
        ),
        BinRule(
            listOf("Plant", "Flower", "Leaf", "Houseplant", "Grass", "Branch", "Wood"),
            "Yard waste",
            "Plant material",
            BinCategory.COMPOST,
            compostSteps
        ),
        BinRule(
            listOf("Napkin", "Tissue", "Paper towel"),
            "Paper towel / napkin",
            "Soiled paper",
            BinCategory.COMPOST,
            compostSteps
        ),

        // Garbage
        BinRule(
            listOf("Cup", "Mug", "Coffee cup", "Disposable cup"),
            "Disposable cup",
            "Lined paper / plastic",
            BinCategory.GARBAGE,
            garbageSteps
        ),
        BinRule(
            listOf("Plastic bag", "Bag", "Shopping bag", "Wrapper", "Chip", "Snack"),
            "Bag / wrapper",
            "Soft plastic",
            BinCategory.GARBAGE,
            garbageSteps
        ),
        BinRule(
            listOf("Styrofoam", "Foam"),
            "Foam container",
            "Polystyrene",
            BinCategory.GARBAGE,
            garbageSteps
        ),
        BinRule(
            listOf("Cutlery", "Fork", "Spoon", "Straw"),
            "Plastic cutlery / straw",
            "Mixed plastic",
            BinCategory.GARBAGE,
            garbageSteps
        ),
        BinRule(
            listOf("Toothbrush", "Pen", "Toy", "Sponge", "Diaper"),
            "Mixed-material item",
            "Mixed materials",
            BinCategory.GARBAGE,
            garbageSteps
        )
    )

    // used when no rule matches
    private val unknown = SortResult(
        "Not sure", "Unknown material", BinCategory.GARBAGE,
        listOf(
            Step("We couldn't recognize this item", "Try again with better lighting."),
            Step("Check the Bin color guide", "Tap the (i) button for help."),
            Step("Follow your local rules", "Your city website has the final answer.")
        )
    )

    // labels are ordered from most to least confident,
    // so the most confident label that matches a rule wins
    fun classify(labels: List<String>): SortResult {
        for (label in labels) {
            for (rule in rules) {
                for (keyword in rule.keywords) {
                    if (keyword.equals(label, ignoreCase = true)) {
                        return SortResult(rule.itemName, rule.material, rule.category, rule.steps)
                    }
                }
            }
        }
        return unknown
    }
}
