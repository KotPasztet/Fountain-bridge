package micheal65536.fountain.utils;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.Map;

public final class GenoaMolangVariablesSerializer implements BedrockPacketSerializer<GenoaMolangVariablesPacket>
{
	public static final GenoaMolangVariablesSerializer INSTANCE = new GenoaMolangVariablesSerializer();

	private GenoaMolangVariablesSerializer()
	{
	}

	@Override
	public void serialize(ByteBuf buffer, BedrockCodecHelper helper, GenoaMolangVariablesPacket packet)
	{
		buffer.writeLongLE(packet.getRuntimeEntityId());
		VarInts.writeUnsignedInt(buffer, packet.getVariables().size());
		for (Map.Entry<String, Float> variable : packet.getVariables().entrySet())
		{
			helper.writeString(buffer, variable.getKey());
			buffer.writeFloatLE(variable.getValue());
		}
	}

	@Override
	public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, GenoaMolangVariablesPacket packet)
	{
		packet.setRuntimeEntityId(buffer.readLongLE());
		int count = VarInts.readUnsignedInt(buffer);
		for (int index = 0; index < count; index++)
		{
			String name = helper.readString(buffer);
			packet.getVariables().put(name, buffer.readFloatLE());
		}
	}
}
