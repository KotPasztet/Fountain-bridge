package micheal65536.fountain.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AdventureExperienceUpdate
{
	public static final String EVENT_TYPE = "adventureExperience";
	private static final String LINE_PREFIX = "1 ";

	public final String instanceId;
	public final String playerId;
	public final int amount;
	public final int total;

	public AdventureExperienceUpdate(@NotNull String instanceId, @NotNull String playerId, int amount, int total)
	{
		this.instanceId = instanceId;
		this.playerId = playerId;
		this.amount = amount;
		this.total = total;
	}

	@Nullable
	public static AdventureExperienceUpdate parseBusLine(@NotNull String line)
	{
		if (!line.startsWith(LINE_PREFIX))
		{
			return null;
		}

		String[] fields = line.substring(LINE_PREFIX.length()).split(":", 3);
		if (fields.length != 3 || !fields[1].equals(EVENT_TYPE))
		{
			return null;
		}

		return parse(fields[2]);
	}

	@Nullable
	public static AdventureExperienceUpdate parse(@NotNull String json)
	{
		try
		{
			JsonObject root = JsonParser.parseString(json).getAsJsonObject();
			String instanceId = root.get("instanceId").getAsString();
			String playerId = root.get("playerId").getAsString();
			int amount = root.get("amount").getAsInt();
			int total = root.get("total").getAsInt();
			if (instanceId.isEmpty() || amount < 0 || total < 1 || total < amount)
			{
				return null;
			}
			return new AdventureExperienceUpdate(instanceId, playerId, amount, total);
		}
		catch (RuntimeException exception)
		{
			return null;
		}
	}
}
