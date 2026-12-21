package net.stillborough.capture.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.stillborough.capture.CaptureMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Puts the camera where the shot wants it, so the player can stand in the picture. */
@Mixin(Camera.class)
abstract class CameraMixin {
  @Shadow
  protected abstract void setPosition(Vec3 pos);

  @Shadow
  protected abstract void setRotation(float yaw, float pitch);

  @Inject(method = "setup", at = @At("TAIL"))
  private void placeCamera(
      BlockGetter area,
      Entity focusedEntity,
      boolean thirdPerson,
      boolean inverseView,
      float partialTick,
      CallbackInfo info) {
    CaptureMode.Scene scene = CaptureMode.scene();
    if (scene != null) {
      setRotation(scene.yaw(), scene.pitch());
      setPosition(scene.eye());
    }
  }
}
