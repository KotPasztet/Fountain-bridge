package micheal65536.fountain;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;
import org.cloudburstmc.netty.channel.raknet.RakChildChannel;
import org.cloudburstmc.netty.channel.raknet.packet.EncapsulatedPacket;
import org.cloudburstmc.netty.handler.codec.raknet.common.DisconnectNotificationHandler;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public final class DelayedDisconnectNotificationHandler extends ChannelInboundHandlerAdapter
{
	public static final String NAME = "fountain-delayed-disconnect-notification";

	private static final short ID_DISCONNECTION_NOTIFICATION = 0x15;
	private static final long DELAY_MILLISECONDS = 100;

	public static void install(@NotNull Channel channel)
	{
		if (channel instanceof RakChildChannel rakChildChannel && rakChildChannel.rakPipeline().get(NAME) == null && rakChildChannel.rakPipeline().get(DisconnectNotificationHandler.NAME) != null)
		{
			rakChildChannel.rakPipeline().addBefore(DisconnectNotificationHandler.NAME, NAME, new DelayedDisconnectNotificationHandler());
		}
	}

	@Override
	public void channelRead(@NotNull ChannelHandlerContext ctx, @NotNull Object msg)
	{
		if (msg instanceof EncapsulatedPacket packet && isDisconnectionNotification(packet.getBuffer()))
		{
			ctx.executor().schedule(() ->
			{
				if (ctx.isRemoved())
				{
					ReferenceCountUtil.release(msg);
				}
				else
				{
					ctx.fireChannelRead(msg);
				}
			}, DELAY_MILLISECONDS, TimeUnit.MILLISECONDS);
			return;
		}
		ctx.fireChannelRead(msg);
	}

	private static boolean isDisconnectionNotification(@NotNull ByteBuf buffer)
	{
		return buffer.isReadable() && buffer.getUnsignedByte(buffer.readerIndex()) == ID_DISCONNECTION_NOTIFICATION;
	}
}
