package de.bixilon.pixlyzer.dummy

import net.minecraft.util.profiling.ProfilerFiller
import java.util.function.Supplier

object DummyProfileFiller : ProfilerFiller {
    override fun startTick() {
    }

    override fun endTick() {
    }

    override fun push(p0: String?) {
    }

    override fun push(p0: Supplier<String>?) {
    }

    override fun pop() {
    }

    override fun popPush(p0: String?) {
    }

    override fun popPush(p0: Supplier<String>?) {
    }

    override fun incrementCounter(p0: String?) {
    }

    override fun incrementCounter(p0: Supplier<String>?) {
    }
}
