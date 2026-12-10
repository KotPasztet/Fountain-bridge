package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.EntityEvent;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

public class BoneShardJavaEntityInstance<T extends BaseBedrockEntityInstance> extends BaseJavaEntityInstanceWithSingleBedrockEntityInstance<T>
{
	private static final float HIT_SOUND_MIN_PITCH = 1.09f;
	private static final float HIT_SOUND_MAX_PITCH = 1.3f;

	public BoneShardJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
	}

	@Override
	public boolean handleEvent(@NotNull EntityEvent entityEvent)
	{
		// status 3 is what Java sends when a projectile hits something
		if (entityEvent == EntityEvent.LIVING_DEATH)
		{
			PlaySoundPacket playSoundPacket = new PlaySoundPacket();
			playSoundPacket.setSound("mob.bone_spider.bone.stab");
			playSoundPacket.setPosition(this.getPos());
			playSoundPacket.setPitch(HIT_SOUND_MIN_PITCH + ThreadLocalRandom.current().nextFloat() * (HIT_SOUND_MAX_PITCH - HIT_SOUND_MIN_PITCH));
			playSoundPacket.setVolume(1.0f);
			this.sendBedrockPacket(playSoundPacket);
			return true;
		}
		return super.handleEvent(entityEvent);
	}
}
