package micheal65536.fountain.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.apache.logging.log4j.LogManager;
import org.cloudburstmc.protocol.bedrock.packet.LoginPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LoginUtils
{
	private static final Map<String, String> DISPLAY_NAMES = new ConcurrentHashMap<>();

	public static void rememberDisplayName(@NotNull String uuid, @NotNull String username)
	{
		if (!username.isBlank())
		{
			DISPLAY_NAMES.put(uuid.toLowerCase(Locale.ROOT), username);
		}
	}

	@NotNull
	public static String getDisplayName(@NotNull String profileName)
	{
		return DISPLAY_NAMES.getOrDefault(profileName.toLowerCase(Locale.ROOT), profileName);
	}

	@Nullable
	public static LoginInfo getLoginInfo(@NotNull LoginPacket loginPacket)
	{
		String uuid = null;
		String username = null;

		String extra = loginPacket.getExtra();

		String[] parts = extra.split("\\.");
		if (parts.length < 2)
		{
			return null;
		}
		String dataBase64 = parts[1];

		String data;
		try
		{
			data = new String(Base64.getUrlDecoder().decode(dataBase64), StandardCharsets.UTF_8);
		}
		catch (IllegalArgumentException exception)
		{
			return null;
		}

		try
		{
			JsonElement root = JsonParser.parseReader(new StringReader(data));

			String platformOnlineId = root.getAsJsonObject().get("PlatformOnlineId").getAsString();
			username = root.getAsJsonObject().get("ThirdPartyName").getAsString();
			uuid = platformOnlineId.toLowerCase(Locale.ROOT);
			LogManager.getLogger().info("Login identity: PlatformOnlineId={}, ThirdPartyName=\"{}\", using player id/uuid {}", platformOnlineId, username, uuid);
		}
		catch (JsonParseException | UnsupportedOperationException | IllegalStateException | NullPointerException exception)
		{
			return null;
		}

		if (uuid == null || username == null)
		{
			return null;
		}

		return new LoginInfo(uuid, username);
	}

	public static final class LoginInfo
	{
		@NotNull
		public final String uuid;
		@NotNull
		public final String username;

		private LoginInfo(@NotNull String uuid, @NotNull String username)
		{
			this.uuid = uuid;
			this.username = username;
		}
	}
}