package javax.microedition.rms;
public class RecordStore {
    public static RecordStore openRecordStore(String n, boolean c) { return new RecordStore(); }
    public int getNumRecords() { return 0; }
    public byte[] getRecord(int id) { return new byte[0]; }
    public void setRecord(int id, byte[] d, int o, int l) {}
    public int addRecord(byte[] d, int o, int l) { return 1; }
    public void closeRecordStore() {}
}
