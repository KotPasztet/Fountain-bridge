package micheal65536.fountain.utils.entities;

import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.utils.GenoaMolangVariablesPacket;

import java.util.Map;

public class JollyLlamaBedrockEntityInstance extends AgeableBedrockEntityInstance
{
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
