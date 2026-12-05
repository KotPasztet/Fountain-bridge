package micheal65536.fountain.utils;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.EntityDataTypeMap;
import org.cloudburstmc.protocol.bedrock.codec.v425_genoa.BedrockCodecHelper_v425_Genoa;
import org.cloudburstmc.protocol.bedrock.codec.v425_genoa.Bedrock_v425_Genoa;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataFormat;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.transformer.FlagTransformer;
import org.jetbrains.annotations.NotNull;

public final class GenoaEntityData extends Bedrock_v425_Genoa
{
	private static final EntityDataTypeMap GENOA_ENTITY_DATA = ENTITY_DATA.toBuilder()
			.remove(91)
			.replace(EntityDataTypes.FLAGS_2, 92, EntityDataFormat.LONG, new FlagTransformer(ENTITY_FLAGS, 1))
			.build();

	@NotNull
	public static BedrockCodecHelper createHelper()
	{
		return new BedrockCodecHelper_v425_Genoa(GENOA_ENTITY_DATA, GAME_RULE_TYPES);
	}

	private GenoaEntityData()
	{
	}
}
