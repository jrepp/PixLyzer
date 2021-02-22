package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState

object DummyBlockGetter : BlockGetter {
    override fun getHeight(): Int {
        return 0
    }

    override fun getMinBuildHeight(): Int {
        return 0
    }

    override fun getBlockEntity(p0: BlockPos?): BlockEntity? {
        return null
    }

    override fun getBlockState(p0: BlockPos?): BlockState {
        return Registry.BLOCK.byId(0).defaultBlockState()
    }

    override fun getFluidState(p0: BlockPos?): FluidState {
        return Registry.FLUID.byId(0).defaultFluidState()
    }
}
