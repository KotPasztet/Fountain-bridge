package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class JollyLlamaJavaEntityInstance<T extends JollyLlamaBedrockEntityInstance> extends AgeableJavaEntityInstance<T>
{
	private static final int GRAZING = 0x01;
	private static final int FERN_DETECTED = 0x02;
	private static final int PRANCING = 0x04;

	private boolean added = false;
	private int activity = 0;
	private int sentActivity = 0;

	public JollyLlamaJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
	}

	@Override
	protected void onAdded()
	{
		super.onAdded();
		this.added = true;
		this.sentActivity = 0;
		this.sendActivityVariables();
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
		getMetadataField(metadata, 22, MetadataType.BYTE, value ->
		{
			this.activity = value & (GRAZING | FERN_DETECTED | PRANCING);
		});
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		super.afterMetadataBatchChange();
		if (this.added)
		{
			this.sendActivityVariables();
		}
	}

	private void sendActivityVariables()
	{
		Map<String, Float> variables = new LinkedHashMap<>();
		int changed = this.activity ^ this.sentActivity;
		if ((changed & GRAZING) != 0)
		{
			variables.put("variable.grazing", (this.activity & GRAZING) != 0 ? 1.0f : 0.0f);
		}
		if ((changed & FERN_DETECTED) != 0)
		{
			variables.put("variable.fern_detected", (this.activity & FERN_DETECTED) != 0 ? 1.0f : 0.0f);
		}
		if ((changed & PRANCING) != 0)
		{
			variables.put("variable.prancing", (this.activity & PRANCING) != 0 ? 1.0f : 0.0f);
		}
		this.sentActivity = this.activity;
		this.bedrockEntityInstance.sendMolangVariables(variables);
	}
}
