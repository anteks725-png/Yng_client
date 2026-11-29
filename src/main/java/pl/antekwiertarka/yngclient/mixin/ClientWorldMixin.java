package pl.antekwiertarka.yngclient.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.antekwiertarka.yngclient.YngClient;
import pl.antekwiertarka.yngclient.module.visuals.AmbienceModule;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void yngclient$customTimeOfDay(CallbackInfoReturnable<Long> cir) {
        if (YngClient.getInstance() == null || YngClient.getInstance().getModuleManager() == null) {
            return;
        }
        AmbienceModule ambience = YngClient.getInstance().getModuleManager().getModule(AmbienceModule.class);
        if (ambience != null && ambience.isEnabled()) {
            cir.setReturnValue(ambience.getTimeMode().getTimeOfDay());
        }
    }

    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void yngclient$customRainGradient(float delta, CallbackInfoReturnable<Float> cir) {
        if (YngClient.getInstance() == null || YngClient.getInstance().getModuleManager() == null) {
            return;
        }
        AmbienceModule ambience = YngClient.getInstance().getModuleManager().getModule(AmbienceModule.class);
        if (ambience != null && ambience.isEnabled()) {
            switch (ambience.getWeatherMode()) {
                case CLEAR -> cir.setReturnValue(0.0f);
                case RAIN -> cir.setReturnValue(1.0f);
                case THUNDER -> cir.setReturnValue(1.0f);
            }
        }
    }

    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
    private void yngclient$customThunderGradient(float delta, CallbackInfoReturnable<Float> cir) {
        if (YngClient.getInstance() == null || YngClient.getInstance().getModuleManager() == null) {
            return;
        }
        AmbienceModule ambience = YngClient.getInstance().getModuleManager().getModule(AmbienceModule.class);
        if (ambience != null && ambience.isEnabled()) {
            if (ambience.getWeatherMode() == AmbienceModule.WeatherMode.THUNDER) {
                cir.setReturnValue(1.0f);
            } else {
                cir.setReturnValue(0.0f);
            }
        }
    }
}
