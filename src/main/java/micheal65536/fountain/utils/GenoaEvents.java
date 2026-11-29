package micheal65536.fountain.utils;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;

public final class GenoaEvents
{
	public static final int BLOCK_DESTROYED = 0;
	public static final int BLOCK_PLACED = 1;
	public static final int ITEM_CONSUMED = 2;
	public static final int ITEM_INTERACTED_WITH = 6;
	public static final int ITEM_PICKED_UP = 7;
	public static final int MOB_KILLED = 8;
	public static final int MOB_PLACED = 9;
	public static final int TOOL_BROKEN = 11;

	public static final int DAMAGE_CAUSE_NONE = -1;

	private static final int HEADER_VERSION = 1;

	private static final AtomicLong nextSequenceNumber = new AtomicLong();

	private GenoaEvents()
	{
		// empty
	}

	@NotNull
	public static byte[] blockDestroyed(@Nullable String playerId, @NotNull String blockCatalogId)
	{
		return record(BLOCK_DESTROYED, root(header(playerId), subject(blockCatalogId), cause(DAMAGE_CAUSE_NONE)));
	}

	@NotNull
	public static byte[] itemConsumed(@Nullable String playerId, @NotNull String itemCatalogId)
	{
		return record(ITEM_CONSUMED, root(header(playerId), subject(itemCatalogId), empty(), empty(), empty()));
	}

	@NotNull
	public static byte[] mobKilled(@Nullable String playerId, @NotNull String mobCatalogId, int damageCause)
	{
		return record(MOB_KILLED, root(header(playerId), subject(mobCatalogId), cause(damageCause)));
	}

	@NotNull
	public static byte[] record(int type, @NotNull Table root)
	{
		byte[] flatBuffer = new Writer().finish(root);
		byte[] record = new byte[13 + flatBuffer.length];
		record[0] = 0;
		putInt(record, 1, type);
		putInt(record, 5, flatBuffer.length);
		putShort(record, 9, 1);
		putShort(record, 11, 0);
		System.arraycopy(flatBuffer, 0, record, 13, flatBuffer.length);
		return record;
	}

	@NotNull
	public static Table root(@NotNull Table header, @NotNull Table subject, @NotNull Table... extras)
	{
		Table root = new Table().set(0, mask(0, 0)).set(1, header).set(2, subject);
		for (int index = 0; index < extras.length; index++)
		{
			root.set(3 + index, extras[index]);
		}
		return root;
	}

	@NotNull
	public static Table header(@Nullable String playerId)
	{
		Table header = new Table().set(0, mask(4, playerId == null ? 0x01 : 0x00));
		if (playerId != null)
		{
			header.set(1, Bytes.string(playerId));
		}
		return header
				.set(2, new U64(nextSequenceNumber.getAndIncrement()))
				.set(3, new U64(System.currentTimeMillis() / 1000))
				.set(4, new U32(HEADER_VERSION));
	}

	@NotNull
	public static Table subject(@NotNull String catalogId)
	{
		return new Table().set(0, mask(3, 0x02 | 0x04)).set(1, Bytes.string(catalogId));
	}

	@NotNull
	public static Table cause(int damageCause)
	{
		return new Table().set(0, mask(3, 0x01 | 0x02)).set(3, new U32(damageCause));
	}

	@NotNull
	public static Table empty()
	{
		return new Table().set(0, mask(0, 0));
	}

	@NotNull
	private static Table mask(int length, int firstByte)
	{
		byte[] bits = new byte[length];
		if (length > 0)
		{
			bits[0] = (byte) firstByte;
		}
		return new Table().set(0, Bytes.vector(bits));
	}

	private static void putInt(byte[] buffer, int position, int value)
	{
		buffer[position] = (byte) value;
		buffer[position + 1] = (byte) (value >> 8);
		buffer[position + 2] = (byte) (value >> 16);
		buffer[position + 3] = (byte) (value >> 24);
	}

	private static void putShort(byte[] buffer, int position, int value)
	{
		buffer[position] = (byte) value;
		buffer[position + 1] = (byte) (value >> 8);
	}

	public static final class Table
	{
		private final TreeMap<Integer, Object> fields = new TreeMap<>();

		@NotNull
		public Table set(int field, @NotNull Object value)
		{
			if (!(value instanceof Table || value instanceof Bytes || value instanceof U32 || value instanceof U64))
			{
				throw new IllegalArgumentException();
			}
			this.fields.put(field, value);
			return this;
		}
	}

	public static final class Bytes
	{
		private final byte[] data;
		private final boolean terminated;

		private Bytes(byte[] data, boolean terminated)
		{
			this.data = data;
			this.terminated = terminated;
		}

		@NotNull
		public static Bytes string(@NotNull String value)
		{
			return new Bytes(value.getBytes(StandardCharsets.UTF_8), true);
		}

		@NotNull
		public static Bytes vector(@NotNull byte[] value)
		{
			return new Bytes(value.clone(), false);
		}
	}

	public static final class U32
	{
		private final int value;

		public U32(int value)
		{
			this.value = value;
		}
	}

	public static final class U64
	{
		private final long value;

		public U64(long value)
		{
			this.value = value;
		}
	}

	private static final class Writer
	{
		private byte[] buffer = new byte[256];
		private int size = 0;

		byte[] finish(@NotNull Table root)
		{
			this.reserve(4);
			int rootPosition = this.writeTable(root);
			this.patchInt(0, rootPosition);
			return Arrays.copyOf(this.buffer, this.size);
		}

		private int writeTable(@NotNull Table table)
		{
			int fieldCount = table.fields.isEmpty() ? 0 : table.fields.lastKey() + 1;
			int[] fieldOffsets = new int[fieldCount];
			int cursor = 4;
			for (int width : new int[]{8, 4})
			{
				for (Map.Entry<Integer, Object> entry : table.fields.entrySet())
				{
					if (width(entry.getValue()) == width)
					{
						cursor = align(cursor, width);
						fieldOffsets[entry.getKey()] = cursor;
						cursor += width;
					}
				}
			}
			int objectSize = align(cursor, 4);

			this.alignTo(2);
			int vtablePosition = this.size;
			this.reserve(4 + 2 * fieldCount);
			this.patchShort(vtablePosition, 4 + 2 * fieldCount);
			this.patchShort(vtablePosition + 2, objectSize);
			for (int field = 0; field < fieldCount; field++)
			{
				this.patchShort(vtablePosition + 4 + 2 * field, fieldOffsets[field]);
			}

			this.alignTo(8);
			int tablePosition = this.size;
			this.reserve(objectSize);
			this.patchInt(tablePosition, tablePosition - vtablePosition);
			for (Map.Entry<Integer, Object> entry : table.fields.entrySet())
			{
				int fieldPosition = tablePosition + fieldOffsets[entry.getKey()];
				Object value = entry.getValue();
				if (value instanceof U32)
				{
					this.patchInt(fieldPosition, ((U32) value).value);
				}
				else if (value instanceof U64)
				{
					this.patchInt(fieldPosition, (int) ((U64) value).value);
					this.patchInt(fieldPosition + 4, (int) (((U64) value).value >>> 32));
				}
			}
			for (Map.Entry<Integer, Object> entry : table.fields.entrySet())
			{
				int fieldPosition = tablePosition + fieldOffsets[entry.getKey()];
				Object value = entry.getValue();
				int childPosition;
				if (value instanceof Table)
				{
					childPosition = this.writeTable((Table) value);
				}
				else if (value instanceof Bytes)
				{
					childPosition = this.writeBytes((Bytes) value);
				}
				else
				{
					continue;
				}
				this.patchInt(fieldPosition, childPosition - fieldPosition);
			}
			return tablePosition;
		}

		private int writeBytes(@NotNull Bytes bytes)
		{
			this.alignTo(4);
			int position = this.size;
			this.reserve(4 + bytes.data.length + (bytes.terminated ? 1 : 0));
			this.patchInt(position, bytes.data.length);
			System.arraycopy(bytes.data, 0, this.buffer, position + 4, bytes.data.length);
			return position;
		}

		private static int width(@NotNull Object value)
		{
			return value instanceof U64 ? 8 : 4;
		}

		private static int align(int value, int alignment)
		{
			return (value + alignment - 1) & -alignment;
		}

		private void alignTo(int alignment)
		{
			this.reserve(align(this.size, alignment) - this.size);
		}

		private void reserve(int count)
		{
			if (this.size + count > this.buffer.length)
			{
				this.buffer = Arrays.copyOf(this.buffer, Math.max(this.buffer.length * 2, this.size + count));
			}
			this.size += count;
		}

		private void patchInt(int position, int value)
		{
			putInt(this.buffer, position, value);
		}

		private void patchShort(int position, int value)
		{
			putShort(this.buffer, position, value);
		}
	}
}
