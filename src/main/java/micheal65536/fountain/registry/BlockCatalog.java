package micheal65536.fountain.registry;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public final class BlockCatalog
{
	private static final int MAX_JAVA_ITEM_ID = 1 << 15;

	private static HashMap<Integer, String> catalogIds = null;

	private BlockCatalog()
	{
		// empty
	}

	@Nullable
	public static synchronized String getCatalogId(int bedrockBlockId)
	{
		if (catalogIds == null)
		{
			catalogIds = build();
		}
		String catalogId = catalogIds.getOrDefault(bedrockBlockId, null);
		if (catalogId == null)
		{
			String name = BedrockBlocks.getName(bedrockBlockId);
			if (name != null)
			{
				catalogId = EarthItemCatalog.getUUID(name, 0);
			}
		}
		return catalogId;
	}

	private static HashMap<Integer, String> build()
	{
		HashMap<String, Integer> javaItemIds = new HashMap<>();
		for (int javaItemId = 0; javaItemId < MAX_JAVA_ITEM_ID; javaItemId++)
		{
			String name = JavaItems.getName(javaItemId, null);
			if (name != null)
			{
				javaItemIds.putIfAbsent(name, javaItemId);
			}
		}

		HashMap<Integer, String> catalogIds = new HashMap<>();
		int maxJavaBlockId = JavaBlocks.getMaxVanillaBlockId();
		for (int javaBlockId = 0; javaBlockId <= maxJavaBlockId; javaBlockId++)
		{
			String javaName = JavaBlocks.getName(javaBlockId, null);
			JavaBlocks.BedrockMapping blockMapping = JavaBlocks.getBedrockMapping(javaBlockId, null);
			if (javaName == null || blockMapping == null)
			{
				continue;
			}
			int stateStart = javaName.indexOf('[');
			Integer javaItemId = javaItemIds.getOrDefault(stateStart >= 0 ? javaName.substring(0, stateStart) : javaName, null);
			if (javaItemId == null)
			{
				continue;
			}
			JavaItems.BedrockMapping itemMapping = JavaItems.getBedrockMapping(javaItemId, null);
			if (itemMapping == null)
			{
				continue;
			}
			String bedrockItemName = BedrockItems.getName(itemMapping.id);
			if (bedrockItemName == null || !bedrockItemName.equals(BedrockBlocks.getName(blockMapping.id)))
			{
				continue;
			}
			String catalogId = EarthItemCatalog.getUUID(bedrockItemName, itemMapping.aux);
			if (catalogId != null)
			{
				catalogIds.putIfAbsent(blockMapping.id, catalogId);
			}
		}
		return catalogIds;
	}
}
