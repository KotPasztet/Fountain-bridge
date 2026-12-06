package micheal65536.fountain.utils.entities;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.utils.GenoaEntityData;
import micheal65536.fountain.utils.GenoaMolangVariablesPacket;

import java.util.Map;
import java.util.Set;

public class MudPigBedrockEntityInstance extends PigBedrockEntityInstance
{
	public boolean muddy = false;

	@Override
	protected void getEntityFlags(@NotNull Set<EntityFlag> entityFlags)
	{
		super.getEntityFlags(entityFlags);
		if (this.muddy)
		{
			entityFlags.add(GenoaEntityData.MUDDY);
		}
	}

	public void sendMolangVariables(@NotNull Map<String, Float> variables)
	{
		if (variables.isEmpty())
		{
			return;
		}
		GenoaMolangVariablesPacket packet = new GenoaMolangVariablesPacket();
		packet.setRuntimeEntityId(this.getInstanceId());
		packet.getVariables().putAll(variables);
		this.sendBedrockPacket(packet);
	}
}
