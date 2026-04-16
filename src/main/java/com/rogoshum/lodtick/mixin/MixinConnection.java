package com.rogoshum.lodtick.mixin;

import com.rogoshum.lodtick.LogUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class MixinConnection {

    @Shadow
    private boolean handlingFault;

    @Shadow
    private Channel channel;

    @Inject(method = "exceptionCaught", at = @At("HEAD"))
    private void onExceptionCaught(ChannelHandlerContext context, Throwable cause, CallbackInfo ci) {
        printStackTrace(context, cause, ci);
    }

    private void printStackTrace(ChannelHandlerContext context, Throwable cause, CallbackInfo ci) {
        this.handlingFault = true;
        if (this.channel.isOpen()) {
            LogUtil.throwable();
            LogUtil.logException(cause);
        }
    }

    @Inject(method = "disconnect", at = @At("HEAD"))
    private void onDisconnect(Component component, CallbackInfo ci) {
        LogUtil.logCurrentStackTrace(component.getString());
        LogUtil.disconnection();
    }
}
