package micheal65536.fountain.utils;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.packet.GenoaEventFlatbufferPacket;

public final class GenoaEventFlatbufferSerializer implements BedrockPacketSerializer<GenoaEventFlatbufferPacket>
{
	public static final GenoaEventFlatbufferSerializer INSTANCE = new GenoaEventFlatbufferSerializer();

	private GenoaEventFlatbufferSerializer()
	{
	}

	@Override
	public void serialize(ByteBuf buffer, BedrockCodecHelper helper, GenoaEventFlatbufferPacket packet)
	{
		helper.writeByteArray(buffer, packet.getByteArr());
	}

	@Override
	public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, GenoaEventFlatbufferPacket packet)
	{
		packet.setByteArr(helper.readByteArray(buffer));
	}
}
