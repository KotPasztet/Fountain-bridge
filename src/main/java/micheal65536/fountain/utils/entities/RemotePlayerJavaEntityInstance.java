package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.player.Animation;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class RemotePlayerJavaEntityInstance extends BaseJavaEntityInstanceWithSingleBedrockEntityInstance<RemotePlayerBedrockEntityInstance>
{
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
	public boolean handleAnimation(@NotNull Animation animation)
	{
		switch (animation)
		{
			case SWING_ARM ->
			{
				this.bedrockEntityInstance.sendAnimation(AnimatePacket.Action.SWING_ARM);
				return true;
			}
			case CRITICAL_HIT ->
			{
				this.bedrockEntityInstance.sendAnimation(AnimatePacket.Action.CRITICAL_HIT);
				return true;
			}
			default ->
			{
				return super.handleAnimation(animation);
			}
		}
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		this.bedrockEntityInstance.nametag = this.bedrockEntityInstance.getName();
		this.bedrockEntityInstance.nametagVisible = true;
		super.afterMetadataBatchChange();
	}
}
