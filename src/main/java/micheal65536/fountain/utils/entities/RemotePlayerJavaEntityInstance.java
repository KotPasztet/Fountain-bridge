package micheal65536.fountain.utils.entities;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class RemotePlayerJavaEntityInstance extends BaseJavaEntityInstanceWithSingleBedrockEntityInstance<RemotePlayerBedrockEntityInstance>
{
	// Bedrock positions players at eye height
	public static final float EYE_HEIGHT = 1.62f;

	public RemotePlayerJavaEntityInstance(@NotNull UUID uuid, @NotNull String name)
	{
		super("minecraft:player", new RemotePlayerBedrockEntityInstance(uuid, name));
		this.bedrockEntityInstance.setAttackCallback(null);
		this.bedrockEntityInstance.setInteractCallback(null);
	}

	@Override
	protected void onPositionChanged()
	{
		this.bedrockEntityInstance.setPos(this.getPos().add(0.0f, EYE_HEIGHT, 0.0f));
		this.bedrockEntityInstance.setOnGround(this.getOnGround());
		this.bedrockEntityInstance.setYaw(this.getYaw());
		this.bedrockEntityInstance.setPitch(this.getPitch());
		this.bedrockEntityInstance.sendPosition();
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		this.bedrockEntityInstance.nametag = this.bedrockEntityInstance.getName();
		this.bedrockEntityInstance.nametagVisible = true;
		super.afterMetadataBatchChange();
	}
}
