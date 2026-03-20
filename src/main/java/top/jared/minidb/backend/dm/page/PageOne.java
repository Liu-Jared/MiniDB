package top.jared.minidb.backend.dm.page;

import java.util.Arrays;

import top.jared.minidb.backend.dm.pageCache.PageCache;
import top.jared.minidb.backend.utils.RandomUtil;

/**
 * 鐗规畩绠＄悊绗竴椤? * ValidCheck
 * db鍚姩鏃剁粰100~107瀛楄妭澶勫～鍏ヤ竴涓殢鏈哄瓧鑺傦紝db鍏抽棴鏃跺皢鍏舵嫹璐濆埌108~115瀛楄妭
 * 鐢ㄤ簬鍒ゆ柇涓婁竴娆℃暟鎹簱鏄惁姝ｅ父鍏抽棴
 */
public class PageOne {
    private static final int OF_VC = 100;
    private static final int LEN_VC = 8;

    public static byte[] InitRaw() {
        byte[] raw = new byte[PageCache.PAGE_SIZE];
        setVcOpen(raw);
        return raw;
    }

    public static void setVcOpen(Page pg) {
        pg.setDirty(true);
        setVcOpen(pg.getData());
    }

    private static void setVcOpen(byte[] raw) {
        System.arraycopy(RandomUtil.randomBytes(LEN_VC), 0, raw, OF_VC, LEN_VC);
    }

    public static void setVcClose(Page pg) {
        pg.setDirty(true);
        setVcClose(pg.getData());
    }

    private static void setVcClose(byte[] raw) {
        System.arraycopy(raw, OF_VC, raw, OF_VC+LEN_VC, LEN_VC);
    }

    public static boolean checkVc(Page pg) {
        return checkVc(pg.getData());
    }

    private static boolean checkVc(byte[] raw) {
        return Arrays.equals(Arrays.copyOfRange(raw, OF_VC, OF_VC+LEN_VC), Arrays.copyOfRange(raw, OF_VC+LEN_VC, OF_VC+2*LEN_VC));
    }
}

