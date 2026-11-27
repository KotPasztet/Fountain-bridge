package micheal65536.fountain.utils.entities;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class RemotePlayerBedrockEntityInstance extends BaseBedrockEntityInstance
{
	@NotNull
	private final UUID uuid;
	@NotNull
	private final String name;

	public RemotePlayerBedrockEntityInstance(@NotNull UUID uuid, @NotNull String name)
	{
		this.uuid = uuid;
		this.name = name;
		this.nametag = name;
		this.nametagVisible = true;
	}

	@NotNull
	public UUID getUuid()
	{
		return this.uuid;
	}

	@NotNull
	public String getName()
	{
		return this.name;
	}
}
