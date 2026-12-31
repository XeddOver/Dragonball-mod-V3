package dev.ultimateblock.dbz.mixin;

import dev.ultimateblock.dbz.Combat;
import dev.ultimateblock.dbz.DbzMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Animaciones del cuerpo: cargar Ki, preparar y lanzar el Kamehameha. */
@Mixin(PlayerModel.class)
public abstract class PlayerPoseMixin extends HumanoidModel<PlayerRenderState> {
    private PlayerPoseMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("TAIL"))
    private void dbz$pose(PlayerRenderState state, CallbackInfo ci) {
        if (Minecraft.getInstance().level == null
                || !(Minecraft.getInstance().level.getEntity(state.id) instanceof Player player)) return;
        Combat c = player.getData(DbzMod.COMBAT);
        float shake = (float) Math.sin(state.ageInTicks * 2.2f) * 0.03f;
        if (c.burst() > 0) {
            // Grito de transformación: brazos abiertos y cabeza hacia atrás
            head.xRot = -0.6f + shake;
            rightArm.xRot = leftArm.xRot = -0.3f + shake * 3;
            rightArm.zRot = 1.0f + shake * 2;
            leftArm.zRot = -1.0f - shake * 2;
            rightLeg.zRot = 0.3f;
            leftLeg.zRot = -0.3f;
        } else if (c.beam() > 0) {
            rightArm.xRot = leftArm.xRot = -1.55f + head.xRot + shake;
            rightArm.yRot = head.yRot - 0.2f;
            leftArm.yRot = head.yRot + 0.2f;
            rightLeg.xRot = 0.4f;
            leftLeg.xRot = -0.4f;
        } else if (c.kame() > 0) {
            // Ambas manos juntas en la cadera derecha; se acercan poco a poco
            float k = Math.min(1f, c.kame() / 10f);
            rightArm.xRot = -0.3f * k + shake;
            rightArm.yRot = 0.3f * k;
            leftArm.xRot = -0.9f * k + shake;
            leftArm.yRot = 0.9f * k;
            body.yRot = 0.35f * k;
            rightLeg.xRot = 0.35f * k;
            leftLeg.xRot = -0.35f * k;
        } else if (c.charging()) {
            rightArm.xRot = leftArm.xRot = -0.25f + shake;
            rightArm.zRot = 0.55f + shake;
            leftArm.zRot = -0.55f - shake;
            rightLeg.zRot = 0.18f;
            leftLeg.zRot = -0.18f;
        } else if (c.flying()) {
            rightArm.xRot = leftArm.xRot = player.isSprinting() ? -3.0f : 0.25f;
            rightArm.zRot = 0.15f;
            leftArm.zRot = -0.15f;
            rightLeg.xRot = 0.1f + shake;
            leftLeg.xRot = 0.35f - shake;
        }
    }
}
