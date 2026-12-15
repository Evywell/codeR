namespace Game.Entity
{
    /// <summary>
    /// Represents a unique object identifier matching the server's GUID system.
    /// 64-bit: type (8 bits) | entry (24 bits) | counter (32 bits).
    /// </summary>
    public class ObjectGuid
    {
        private const int TypeShift = 56;
        private const int EntryShift = 32;
        private const ulong EntryMask = 0xFFFFFF;
        private const ulong CounterMask = 0xFFFFFFFF;

        private readonly ulong _rawValue;

        private ObjectGuid(ulong rawValue)
        {
            _rawValue = rawValue;
        }

        public int HighGuid => (int)(_rawValue >> TypeShift);

        public bool IsPlayer() => HighGuid == (int)GuidType.Player;

        public bool IsGameObject() => HighGuid == (int)GuidType.GameObject;

        public bool IsScriptableObject() => HighGuid == (int)GuidType.ScriptableObject;

        public GuidType GetGuidType()
        {
            if (IsPlayer()) return GuidType.Player;
            if (IsGameObject()) return GuidType.GameObject;
            if (IsScriptableObject()) return GuidType.ScriptableObject;
            return GuidType.GameObject;
        }

        public ulong GetRawValue() => _rawValue;

        public uint GetEntry() => (uint)((_rawValue >> EntryShift) & EntryMask);

        public uint GetCounter() => (uint)(_rawValue & CounterMask);

        public override bool Equals(object obj)
        {
            if (obj == null || GetType() != obj.GetType())
                return false;

            return GetRawValue() == ((ObjectGuid)obj).GetRawValue();
        }

        public override int GetHashCode() => GetRawValue().GetHashCode();

        public override string ToString() => $"ObjectGuid(type={GetGuidType()}, entry={GetEntry()}, counter={GetCounter()})";

        /// <summary>
        /// Reconstructs an ObjectGuid from a raw 64-bit value (as received from the server).
        /// </summary>
        public static ObjectGuid From(ulong value) => new ObjectGuid(value);
    }

    public enum GuidType : int
    {
        GameObject = 0x00,
        Player = 0x01,
        ScriptableObject = 0x02,
    }
}
