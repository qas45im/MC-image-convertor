package com.example.data.model

object SampleBuilds {
    val diamondSword = MinecraftBuild(
        id = "sample_diamond_sword",
        title = "Diamond Sword Pixel Art",
        description = "Classic iconic Minecraft Diamond Sword 16x16 pixel art design.",
        buildType = "Pixel Art",
        width = 16,
        height = 16,
        depth = 1,
        difficulty = "Easy",
        estimatedMinutes = 15,
        imageUri = null,
        materials = listOf(
            MaterialItem("oak_planks", "Oak Planks", 8, "#A27443", "Wood", "Chop Oak trees in forest biomes"),
            MaterialItem("spruce_wood", "Spruce Wood", 4, "#5C3E21", "Wood", "Found in Taiga biomes"),
            MaterialItem("diamond_block", "Diamond Block", 12, "#4AEDD9", "Valuable", "Craft with 9 Diamonds mined below Y=-58"),
            MaterialItem("cyan_concrete", "Cyan Concrete", 16, "#15899A", "Concrete", "Craft with Sand, Gravel, Cyan Dye & Water"),
            MaterialItem("black_wool", "Black Wool", 28, "#18181A", "Wool", "Shear black sheep or dye white wool with Ink Sacs")
        ),
        layers = listOf(
            BuildLayer(
                layerIndex = 1,
                layerName = "Layer 1 (Complete Design)",
                grid = listOf(
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "B", "B"),
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "B", "D", "B"),
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "B", "D", "C", "B"),
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "B", "D", "C", ".", "B"),
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "B", "D", "C", ".", ".", "."),
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", ".", "B", "D", "C", ".", ".", ".", "."),
                    listOf(".", ".", ".", ".", ".", ".", ".", ".", "B", "D", "C", ".", ".", ".", ".", "."),
                    listOf(".", ".", ".", ".", ".", ".", ".", "B", "D", "C", ".", ".", ".", ".", ".", "."),
                    listOf(".", ".", ".", ".", ".", ".", "B", "D", "C", ".", ".", ".", ".", ".", ".", "."),
                    listOf(".", ".", ".", ".", ".", "B", "D", "C", ".", ".", ".", ".", ".", ".", ".", "."),
                    listOf(".", ".", ".", "B", "S", "D", "C", ".", ".", ".", ".", ".", ".", ".", ".", "."),
                    listOf(".", ".", "B", "W", "B", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "."),
                    listOf(".", "B", "W", "S", "B", ".", ".", ".", ".", ".", ".", ".", ".", ".", ".", "."),
                    listOf("B", "W", "B", ".", ".", "B", ".", ".", ".", ".", ".", ".", ".", ".", ".", "."),
                    listOf("B", "B", ".", ".", ".", ".", "B", ".", ".", ".", ".", ".", ".", ".", ".", "."),
                    listOf(".", ".", ".", ".", ".", ".", ".", "B", ".", ".", ".", ".", ".", ".", ".", ".")
                ),
                blockLegend = mapOf(
                    "." to BlockCell("AIR", "Air", "#00000000"),
                    "B" to BlockCell("BLACK_WOOL", "Black Wool", "#18181A"),
                    "D" to BlockCell("DIAMOND_BLOCK", "Diamond Block", "#4AEDD9"),
                    "C" to BlockCell("CYAN_CONCRETE", "Cyan Concrete", "#15899A"),
                    "W" to BlockCell("OAK_PLANKS", "Oak Planks", "#A27443"),
                    "S" to BlockCell("SPRUCE_WOOD", "Spruce Wood", "#5C3E21")
                ),
                layerNotes = "Start placing from the hilt (bottom-left) to lock in the angle before extending the diamond blade."
            )
        ),
        supportGuide = SupportGuide(
            scaffoldingInstructions = listOf(
                "Build a 1-block wide dirt vertical frame on the back if building upright in survival.",
                "Place torch on base block to avoid creeper spawns while working at night."
            ),
            gravityBlockCautions = listOf(
                "No sand or gravel used in this build — all blocks are stable without support."
            ),
            survivalSafetyTips = listOf(
                "Use scaffolding or dirt pillars to reach the tip (Y=16). Keep water bucket in off-hand for safe fall landing."
            )
        )
    )

    val creeperFace = MinecraftBuild(
        id = "sample_creeper_face",
        title = "Creeper Face Wall Art",
        description = "12x12 iconic green Creeper face ideal for base entrance or wall art.",
        buildType = "Pixel Art",
        width = 12,
        height = 12,
        depth = 1,
        difficulty = "Easy",
        estimatedMinutes = 10,
        imageUri = null,
        materials = listOf(
            MaterialItem("lime_concrete", "Lime Concrete", 96, "#5EA818", "Concrete", "Sand + Gravel + Lime Dye + Water"),
            MaterialItem("green_concrete", "Green Concrete", 24, "#375416", "Concrete", "Sand + Gravel + Cactus Green Dye + Water"),
            MaterialItem("black_concrete", "Black Concrete", 24, "#080A0F", "Concrete", "Sand + Gravel + Ink Sac Dye + Water")
        ),
        layers = listOf(
            BuildLayer(
                layerIndex = 1,
                layerName = "Layer 1 (Face Grid)",
                grid = listOf(
                    listOf("L", "L", "L", "L", "L", "L", "L", "L", "L", "L", "L", "L"),
                    listOf("L", "G", "L", "L", "L", "L", "L", "L", "L", "L", "G", "L"),
                    listOf("L", "L", "B", "B", "L", "L", "L", "L", "B", "B", "L", "L"),
                    listOf("L", "L", "B", "B", "L", "L", "L", "L", "B", "B", "L", "L"),
                    listOf("L", "L", "L", "L", "B", "B", "B", "B", "L", "L", "L", "L"),
                    listOf("L", "L", "L", "B", "B", "B", "B", "B", "B", "L", "L", "L"),
                    listOf("L", "L", "L", "B", "B", "B", "B", "B", "B", "L", "L", "L"),
                    listOf("L", "L", "L", "B", "L", "L", "L", "L", "B", "L", "L", "L"),
                    listOf("L", "G", "L", "L", "L", "L", "L", "L", "L", "L", "G", "L"),
                    listOf("L", "L", "L", "L", "L", "L", "L", "L", "L", "L", "L", "L"),
                    listOf("L", "L", "G", "L", "L", "L", "L", "L", "L", "G", "L", "L"),
                    listOf("L", "L", "L", "L", "L", "L", "L", "L", "L", "L", "L", "L")
                ),
                blockLegend = mapOf(
                    "L" to BlockCell("LIME_CONCRETE", "Lime Concrete", "#5EA818"),
                    "G" to BlockCell("GREEN_CONCRETE", "Green Concrete", "#375416"),
                    "B" to BlockCell("BLACK_CONCRETE", "Black Concrete", "#080A0F")
                )
            )
        ),
        supportGuide = SupportGuide(
            scaffoldingInstructions = listOf("Can be built flat on ground or mounted directly onto a stone wall."),
            gravityBlockCautions = listOf("If using Lime Wool instead of Concrete, keep away from fire/lava sources."),
            survivalSafetyTips = listOf("Ensure surrounding wall is illuminated to 15 light level.")
        )
    )
}
