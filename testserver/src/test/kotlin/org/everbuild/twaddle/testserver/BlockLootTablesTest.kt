package org.everbuild.twaddle.testserver

import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe
import net.kyori.adventure.key.Key
import net.minestom.server.component.DataComponents
import net.minestom.server.coordinate.BlockVec
import net.minestom.server.instance.block.Block
import net.minestom.server.item.ItemStack
import net.minestom.server.item.Material
import net.minestom.server.item.component.EnchantmentList
import net.minestom.server.item.enchant.Enchantment
import org.everbuild.twaddle.core.test.envTest
import org.everbuild.twaddle.datapack_primitives.context.DataContext
import org.everbuild.twaddle.loot.blockBreak

val BlockLootTablesTest by testSuite {
    test("block loot table paths retain their blocks namespace path") {
        val pattern = blockLootTablePattern()

        pattern.key("data/minecraft/loot_table/blocks/redstone_ore.json") shouldBe Key.key("minecraft:blocks/redstone_ore")
        pattern.key("data/minecraft/loot_table/blocks/target.json") shouldBe Key.key("minecraft:blocks/target")
    }

    test("block loot table pattern ignores non-block loot tables") {
        val pattern = blockLootTablePattern()

        pattern.key("data/loot_test/loot_table/test/example.json") shouldBe null
        pattern.key("data/minecraft/loot_table/entities/creeper.json") shouldBe null
        pattern.key("data/minecraft/loot_table/blocks.json") shouldBe null
    }

    envTest("vanilla block loot evaluates the named Silk Touch and shears predicates") { env ->
        val loot = BlockLootTables.load()
        val instance = env.createEmptyInstance()
        val pickaxe = ItemStack.of(Material.DIAMOND_PICKAXE)
        val silkTouchPickaxe = pickaxe.with(DataComponents.ENCHANTMENTS, EnchantmentList(Enchantment.SILK_TOUCH, 1))

        fun drops(block: Block, tool: ItemStack) = loot.generate(
            Key.key("minecraft", "blocks/${block.key().value()}"),
            DataContext.blockBreak(instance, block, BlockVec.ZERO, tool = tool),
        )

        drops(Block.DIAMOND_ORE, silkTouchPickaxe) shouldBe listOf(ItemStack.of(Material.DIAMOND_ORE))
        drops(Block.DIAMOND_ORE, pickaxe) shouldBe listOf(ItemStack.of(Material.DIAMOND))
        drops(Block.FERN, ItemStack.of(Material.SHEARS)) shouldBe listOf(ItemStack.of(Material.FERN))
    }
}
