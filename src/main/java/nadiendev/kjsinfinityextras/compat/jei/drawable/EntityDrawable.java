package nadiendev.kjsinfinityextras.compat.jei.drawable;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class EntityDrawable implements IDrawable {
    private final String entityId;
    @Nullable
    private final EntityType<?> type;
    private final float scale;
    private int width = -1;
    private int height = -1;
    private float rotation = 30F;
    private float pitch = 0F;
    private float spin;
    private int offsetX;
    private int offsetY;
    @Nullable
    private Entity entity;
    @Nullable
    private ClientLevel entityLevel;
    private boolean failed;

    public EntityDrawable(String entityId, float scale) {
        this.entityId = entityId;
        this.type = EntityType.byString(entityId == null ? "" : entityId).orElse(null);
        this.scale = scale > 0F ? scale : 16F;

        if (type == null) {
            ConsoleJS.CLIENT.warn("JEIHelpers.entity: unknown entity type '" + entityId + "'");
        }
    }

    public EntityDrawable size(int width, int height) {
        if (width > 0 && height > 0) {
            this.width = width;
            this.height = height;
        }

        return this;
    }

    public EntityDrawable rotation(float degrees) {
        this.rotation = degrees;
        return this;
    }

    public EntityDrawable pitch(float degrees) {
        this.pitch = degrees;
        return this;
    }

    public EntityDrawable spin(float degreesPerSecond) {
        this.spin = degreesPerSecond;
        return this;
    }

    public EntityDrawable offset(int x, int y) {
        this.offsetX = x;
        this.offsetY = y;
        return this;
    }

    @Override
    public int getWidth() {
        return width > 0 ? width : type == null ? 16 : Math.max(16, (int) Math.ceil(type.getWidth() * scale) + 4);
    }

    @Override
    public int getHeight() {
        return height > 0 ? height : type == null ? 16 : Math.max(16, (int) Math.ceil(type.getHeight() * scale) + 4);
    }

    @Nullable
    private Entity entity() {
        Minecraft minecraft = Minecraft.getInstance();

        if (type == null || failed || minecraft.level == null) {
            return null;
        }

        if (entity == null || entityLevel != minecraft.level) {
            try {
                entity = type.create(minecraft.level);
                entityLevel = minecraft.level;
            } catch (Throwable ex) {
                failed = true;
                ConsoleJS.CLIENT.error("JEIHelpers.entity: could not create '" + entityId + "': " + ex);
                return null;
            }
        }

        return entity;
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        Entity current = entity();

        if (current == null) {
            return;
        }

        float yaw = rotation + (spin == 0F ? 0F : (Util.getMillis() % 3600000L) / 1000F * spin);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + getWidth() / 2F + offsetX, y + getHeight() - 2 + offsetY, 100F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotationDegrees(180F));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);

        try {
            RenderSystem.runAsFancy(() -> dispatcher.render(current, 0D, 0D, 0D, 0F, 1F, pose, graphics.bufferSource(), 15728880));
            graphics.flush();
        } catch (Throwable ex) {
            failed = true;
            ConsoleJS.CLIENT.error("JEIHelpers.entity: could not render '" + entityId + "': " + ex);
        } finally {
            dispatcher.setRenderShadow(true);
            pose.popPose();
            Lighting.setupFor3DItems();
        }
    }
}
