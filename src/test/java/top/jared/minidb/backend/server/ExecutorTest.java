package top.jared.minidb.backend.server;

import java.io.File;
import java.util.concurrent.CountDownLatch;

import org.junit.Test;

import top.jared.minidb.backend.dm.DataManager;
import top.jared.minidb.backend.tbm.TableManager;
import top.jared.minidb.backend.tm.TransactionManager;
import top.jared.minidb.backend.vm.VersionManager;

public class ExecutorTest {
    String path = "/tmp/mydb";
    long mem = (1 << 20) * 64;

    byte[] CREATE_TABLE = "create table test_table id int32 (index id)".getBytes();
    byte[] INSERT = "insert into test_table values 2333".getBytes();

    private Executor testCreate() throws Exception {
        // Tests use a fixed path; ensure idempotent behavior if previous runs crashed.
        new File(path + ".xid").delete();
        new File(path + ".log").delete();
        new File(path + ".db").delete();
        new File(path + ".bt").delete();

        TransactionManager tm = TransactionManager.create(path);
        DataManager dm = DataManager.create(path, mem, tm);
        VersionManager vm = VersionManager.newVersionManager(tm, dm);
        TableManager tbm = TableManager.create(path, vm, dm);
        Executor exe = new Executor(tbm);
        exe.execute(CREATE_TABLE);
        return exe;
    }

    private void testInsert(Executor exe, int times, int no) throws Exception {
        for (int i = 0; i < times; i++) {
            System.out.print(no+":"+i + ":");
            exe.execute(INSERT);
        }
    }
    
    @Test
    public void testInsert10000() throws Exception {
        Executor exe = testCreate();
        testInsert(exe, 10000, 1);
        new File(path + ".db").delete();
        new File(path + ".bt").delete();
        new File(path + ".log").delete();
        new File(path + ".xid").delete();
    }

    private void testMultiInsert(int total, int noWorkers) throws Exception {
        Executor exe = testCreate();
        // 杩欓噷蹇呴』鐢ㄤ笉鍚岀殑executor锛屽惁鍒欎細鍑虹幇骞跺彂闂
        TableManager tbm = exe.tbm;
        int w = total/noWorkers;
        CountDownLatch cdl = new CountDownLatch(noWorkers);
        for(int i = 0; i < noWorkers; i ++) {
            final int no = i;
            new Thread(new Runnable(){
                @Override
                public void run() {
                    try {
                        testInsert(new Executor(tbm), w, no);
                        cdl.countDown();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }).start();
        }
        cdl.await();
    }

    @Test
    public void test100000With4() throws Exception {
        testMultiInsert(10000, 4);
        new File(path + ".db").delete();
        new File(path + ".bt").delete();
        new File(path + ".log").delete();
        new File(path + ".xid").delete();
    }
}

