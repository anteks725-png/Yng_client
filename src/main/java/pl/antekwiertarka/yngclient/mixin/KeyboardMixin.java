package pl.antekwiertarka.yngclient.mixin;

import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.antekwiertarka.yngclient.YngClient;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void yngclient$onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (YngClient.getInstance() != null) {
            YngClient.getInstance().onKeyPress(key, action);
        }
    }
}
