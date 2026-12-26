plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.1-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)
    properties {
        tags(version, loader)
    }
    constants {
        match(loader, "fabric")
    }
    replacements {
        string(current.parsed < "1.21") {
            replace("ResourceLocation.fromNamespaceAndPath(", "new ResourceLocation(")
            replace("ResourceLocation.withDefaultNamespace(", "new ResourceLocation(")
        }
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation.fromNamespaceAndPath(", "Identifier.fromNamespaceAndPath(")
            replace("ResourceLocation.withDefaultNamespace(", "Identifier.withDefaultNamespace(")
            replace("ResourceLocation", "Identifier")
        }
        string(current.parsed >= "1.21.9") {
            replace(".isClientSide ", ".isClientSide() ")
            replace(".isClientSide)", ".isClientSide())")
            replace(".isClientSide&&", ".isClientSide()&&")
            replace(".isClientSide &&", ".isClientSide() &&")
            replace(".isClientSide;", ".isClientSide();")
        }
        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
            replace("PayloadTypeRegistry.playS2C()", "PayloadTypeRegistry.clientboundPlay()")
            replace("PayloadTypeRegistry.playC2S()", "PayloadTypeRegistry.serverboundPlay()")
            replace(".setScreen(", ".setScreenAndShow(")
            replace(".getTags()", ".entityTags()")
            replace(".hurtMarked =", ".needsSync =")
            replace("world.random", "world.getRandom()")
            replace("level.random", "level.getRandom()")
            replace("net.minecraft.client.renderer.state.CameraRenderState", "net.minecraft.client.renderer.state.level.CameraRenderState")
        }
        string(current.parsed >= "26.2") {
            replace("EntityType.TEXT_DISPLAY", "net.minecraft.world.entity.EntityTypes.TEXT_DISPLAY")
            replace("EntityType.PARROT", "net.minecraft.world.entity.EntityTypes.PARROT")
            replace("EntityType.AXOLOTL", "net.minecraft.world.entity.EntityTypes.AXOLOTL")
            replace("EntityType.FOX", "net.minecraft.world.entity.EntityTypes.FOX")
            replace("EntityType.BEE", "net.minecraft.world.entity.EntityTypes.BEE")
            replace("EntityType.ALLAY", "net.minecraft.world.entity.EntityTypes.ALLAY")
            replace("Blocks.OXIDIZED_COPPER", "Blocks.COPPER_BLOCK.weathering().oxidized()")
            replace("Blocks.BLACK_CONCRETE", "Blocks.CONCRETE.black()")
            replace("Blocks.CYAN_CONCRETE", "Blocks.CONCRETE.cyan()")
            replace("Blocks.PURPLE_CARPET", "Blocks.CARPET.purple()")
            replace("Blocks.RED_CARPET", "Blocks.CARPET.red()")
            replace("Blocks.BLACK_STAINED_GLASS_PANE", "Blocks.STAINED_GLASS_PANE.black()")
            replace("Blocks.PURPLE_WOOL", "Blocks.WOOL.purple()")
            replace("Blocks.MAGENTA_WOOL", "Blocks.WOOL.magenta()")
        }
        string(current.parsed >= "26.3") {
            replace(".setInvulnerable(", ".setPermanentlyInvulnerable(")
        }
        string(current.parsed >= "26.4") {
            replace("com.mojang.brigadier.arguments.IntegerArgumentType", "net.minecraft.commands.arguments.IntegerArgument")
            replace("IntegerArgumentType", "IntegerArgument")
            replace("com.mojang.brigadier.arguments.StringArgumentType", "net.minecraft.commands.arguments.StringArgument")
            replace("StringArgumentType", "StringArgument")
        }
    }
}
