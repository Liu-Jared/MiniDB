package top.jared.minidb.backend.common;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import top.jared.minidb.common.Error;

/**
 * AbstractCache 瀹炵幇浜嗕竴涓紩鐢ㄨ鏁扮瓥鐣ョ殑缂撳瓨
 */
public abstract class AbstractCache<T> {
    private HashMap<Long, T> cache;                     // 瀹為檯缂撳瓨鐨勬暟鎹?
    private HashMap<Long, Integer> references;          // 鍏冪礌鐨勫紩鐢ㄤ釜鏁?
    private HashMap<Long, Boolean> getting;             // 姝ｅ湪鑾峰彇鏌愯祫婧愮殑绾跨▼
    private int maxResource;                            // 缂撳瓨鐨勬渶澶х紦瀛樿祫婧愭暟
    private int count = 0;                              // 缂撳瓨涓厓绱犵殑涓暟
    private Lock lock;

    public AbstractCache(int maxResource) {
        this.maxResource = maxResource;
        cache = new HashMap<>();
        references = new HashMap<>();
        getting = new HashMap<>();
        lock = new ReentrantLock();
    }

    protected T get(long key) throws Exception {
        while(true) {
            lock.lock();
            if(getting.containsKey(key)) {
                // 璇锋眰鐨勮祫婧愭鍦ㄨ鍏朵粬绾跨▼鑾峰彇
                lock.unlock();
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    continue;
                }
                continue;
            }

            if(cache.containsKey(key)) {
                // 璧勬簮鍦ㄧ紦瀛樹腑锛岀洿鎺ヨ繑鍥?
                T obj = cache.get(key);
                references.put(key, references.get(key) + 1);
                lock.unlock();
                return obj;
            }

            if(maxResource > 0 && count == maxResource) {
                lock.unlock();
                throw Error.CacheFullException;
            }
            count ++;
            getting.put(key, true);
            lock.unlock();
            break;
        }

        T obj = null;
        try {
            obj = getForCache(key);
        } catch(Exception e) {
            lock.lock();
            count --;
            getting.remove(key);
            lock.unlock();
            throw e;
        }

        lock.lock();
        getting.remove(key);
        cache.put(key, obj);
        references.put(key, 1);
        lock.unlock();
        
        return obj;
    }

    /**
     * 寮鸿閲婃斁涓€涓紦瀛?     */
    protected void release(long key) {
        lock.lock();
        try {
            int ref = references.get(key)-1;
            if(ref == 0) {
                T obj = cache.get(key);
                releaseForCache(obj);
                references.remove(key);
                cache.remove(key);
                count --;
            } else {
                references.put(key, ref);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 鍏抽棴缂撳瓨锛屽啓鍥炴墍鏈夎祫婧?     */
    protected void close() {
        lock.lock();
        try {
            Set<Long> keys = cache.keySet();
            for (long key : keys) {
                T obj = cache.get(key);
                releaseForCache(obj);
                references.remove(key);
                cache.remove(key);
            }
        } finally {
            lock.unlock();
        }
    }


    /**
     * 褰撹祫婧愪笉鍦ㄧ紦瀛樻椂鐨勮幏鍙栬涓?     */
    protected abstract T getForCache(long key) throws Exception;
    /**
     * 褰撹祫婧愯椹遍€愭椂鐨勫啓鍥炶涓?     */
    protected abstract void releaseForCache(T obj);
}

