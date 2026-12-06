package micheal65536.fountain.utils;

import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacketHandler;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacketType;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.LinkedHashMap;
import java.util.Map;

public final class GenoaMolangVariablesPacket implements BedrockPacket
{
	private long runtimeEntityId;
	private final Map<String, Float> variables = new LinkedHashMap<>();

	public long getRuntimeEntityId()
	{
		return this.runtimeEntityId;
	}

	public void setRuntimeEntityId(long runtimeEntityId)
	{
		this.runtimeEntityId = runtimeEntityId;
	}

	public Map<String, Float> getVariables()
	{
		return this.variables;
	}

	@Override
	public PacketSignal handle(BedrockPacketHandler handler)
	{
		return PacketSignal.UNHANDLED;
	}

	@Override
	public BedrockPacketType getPacketType()
	{
		return BedrockPacketType.GENOA_SET_ACTOR_MOLANG_VARIABLES;
	}

	@Override
	public String toString()
	{
		return "GenoaMolangVariablesPacket(runtimeEntityId=" + this.runtimeEntityId + ", variables=" + this.variables + ")";
	}
}
