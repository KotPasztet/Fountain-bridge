package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class BoneSpiderJavaEntityInstance<T extends BoneSpiderBedrockEntityInstance> extends SpiderJavaEntityInstance<T>
{
	private boolean added = false;
	private boolean spitting = false;
	private boolean sentSpitting = false;

	public BoneSpiderJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
	}

	@Override
	protected void onAdded()
	{
		super.onAdded();
		this.added = true;
		this.sentSpitting = false;
		this.sendSpitVariable();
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
		getMetadataField(metadata, 17, MetadataType.BOOLEAN, value ->
		{
			this.spitting = value;
		});
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		super.afterMetadataBatchChange();
		if (this.added)
		{
			this.sendSpitVariable();
		}
	}

	private void sendSpitVariable()
	{
		if (this.spitting && !this.sentSpitting)
		{
			this.bedrockEntityInstance.sendMolangVariables(Map.of("variable.start_shooting_animation", 1.0f));
		}
		this.sentSpitting = this.spitting;
	}
}
