package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.ITickTimer;
import net.minecraft.Util;

public class ScriptTickTimer implements ITickTimer {
    private final int ticksPerCycle;
    private final int maxValue;
    private final boolean countDown;
    private final long start = Util.getMillis();

    public ScriptTickTimer(int ticksPerCycle, int maxValue, boolean countDown) {
        this.ticksPerCycle = Math.max(1, ticksPerCycle);
        this.maxValue = Math.max(1, maxValue);
        this.countDown = countDown;
    }

    @Override
    public int getValue() {
        long ticks = (Util.getMillis() - start) / 50L;
        int value = (int) ((ticks % ticksPerCycle) * maxValue / ticksPerCycle);
        return countDown ? maxValue - value : value;
    }

    @Override
    public int getMaxValue() {
        return maxValue;
    }

    public float getProgress() {
        return getValue() / (float) maxValue;
    }
}
