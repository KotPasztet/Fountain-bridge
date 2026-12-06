package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class MudPigJavaEntityInstance<T extends MudPigBedrockEntityInstance> extends PigJavaEntityInstance<T>
{
	private static final int SEEKING_MUD = 0x01;
	private static final int ROLLING_IN_MUD = 0x02;

	private boolean added = false;
	private int mudActivity = 0;
	private int sentMudActivity = 0;
	private int mudCelebrations = -1;
	private boolean celebrate = false;

	public MudPigJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
	}

	@Override
	protected void onAdded()
	{
		super.onAdded();
		this.added = true;
		this.celebrate = false;
		this.sendMudVariables();
	}

	@Override
	protected void onRemoved()
	{
		this.added = false;
		super.onRemoved();
	}

	@Override
	protected void onMetadataFieldChanged(@NotNull EntityMetadata<?, ? extends MetadataType<?>> metadata)
	{
		super.onMetadataFieldChanged(metadata);
		getMetadataField(metadata, 19, MetadataType.BOOLEAN, value ->
		{
			this.bedrockEntityInstance.muddy = value;
		});
		getMetadataField(metadata, 20, MetadataType.BYTE, value ->
		{
			this.mudActivity = value & (SEEKING_MUD | ROLLING_IN_MUD);
		});
		getMetadataField(metadata, 21, MetadataType.INT, value ->
		{
			if (this.mudCelebrations >= 0 && value > this.mudCelebrations)
			{
				this.celebrate = true;
			}
			this.mudCelebrations = value;
		});
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		super.afterMetadataBatchChange();
		if (this.added)
		{
			this.sendMudVariables();
		}
	}

	private void sendMudVariables()
	{
		Map<String, Float> variables = new LinkedHashMap<>();
		int changed = this.mudActivity ^ this.sentMudActivity;
		if ((changed & SEEKING_MUD) != 0)
		{
			variables.put("variable.seek_mud", (this.mudActivity & SEEKING_MUD) != 0 ? 1.0f : 0.0f);
		}
		if ((changed & ROLLING_IN_MUD) != 0)
		{
			variables.put("variable.mud_rolling", (this.mudActivity & ROLLING_IN_MUD) != 0 ? 1.0f : 0.0f);
		}
		if (this.celebrate)
		{
			variables.put("variable.celebrate_mud", 1.0f);
			this.celebrate = false;
		}
		this.sentMudActivity = this.mudActivity;
		this.bedrockEntityInstance.sendMolangVariables(variables);
	}
}
