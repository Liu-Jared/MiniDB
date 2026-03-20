package top.jared.minidb.backend.dm.page;

import java.util.Arrays;

import top.jared.minidb.backend.dm.pageCache.PageCache;
import top.jared.minidb.backend.utils.Parser;

/**
 * PageX绠＄悊鏅€氶〉
 * 鏅€氶〉缁撴瀯
 * [FreeSpaceOffset] [Data]
 * FreeSpaceOffset: 2瀛楄妭 绌洪棽浣嶇疆寮€濮嬪亸绉? */
public class PageX {
    
    private static final short OF_FREE = 0;
    private static final short OF_DATA = 2;
    public static final int MAX_FREE_SPACE = PageCache.PAGE_SIZE - OF_DATA;

    public static byte[] initRaw() {
        byte[] raw = new byte[PageCache.PAGE_SIZE];
        setFSO(raw, OF_DATA);
        return raw;
    }

    private static void setFSO(byte[] raw, short ofData) {
        System.arraycopy(Parser.short2Byte(ofData), 0, raw, OF_FREE, OF_DATA);
    }

    // 鑾峰彇pg鐨凢SO
    public static short getFSO(Page pg) {
        return getFSO(pg.getData());
    }

    private static short getFSO(byte[] raw) {
        return Parser.parseShort(Arrays.copyOfRange(raw, 0, 2));
    }

    // 灏唕aw鎻掑叆pg涓紝杩斿洖鎻掑叆浣嶇疆
    public static short insert(Page pg, byte[] raw) {
        pg.setDirty(true);
        short offset = getFSO(pg.getData());
        System.arraycopy(raw, 0, pg.getData(), offset, raw.length);
        setFSO(pg.getData(), (short)(offset + raw.length));
        return offset;
    }

    // 鑾峰彇椤甸潰鐨勭┖闂茬┖闂村ぇ灏?
    public static int getFreeSpace(Page pg) {
        return PageCache.PAGE_SIZE - (int)getFSO(pg.getData());
    }

    // 灏唕aw鎻掑叆pg涓殑offset浣嶇疆锛屽苟灏唒g鐨刼ffset璁剧疆涓鸿緝澶х殑offset
    public static void recoverInsert(Page pg, byte[] raw, short offset) {
        pg.setDirty(true);
        System.arraycopy(raw, 0, pg.getData(), offset, raw.length);

        short rawFSO = getFSO(pg.getData());
        if(rawFSO < offset + raw.length) {
            setFSO(pg.getData(), (short)(offset+raw.length));
        }
    }

    // 灏唕aw鎻掑叆pg涓殑offset浣嶇疆锛屼笉鏇存柊update
    public static void recoverUpdate(Page pg, byte[] raw, short offset) {
        pg.setDirty(true);
        System.arraycopy(raw, 0, pg.getData(), offset, raw.length);
    }
}

