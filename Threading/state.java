package Threading;

import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.*;

public class state {
    public static final long MAX_BUFFER_SIZE = 50 * 1024 * 1024;
    public static final int MIN_CHUNK_SIZE = 64 ;
    public static final int MAX_CHUNK_SIZE = 256;

    public static final ConcurrentHashMap<String, Worker> connectedOnline = new ConcurrentHashMap<>();
    public static final Set<String> Users = ConcurrentHashMap.newKeySet();
    public static final ConcurrentHashMap<String, List<String>> messagesRecords = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<String, List<FileInfo>> FileList = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<String, List<fileRequest>> FileRequests = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<String, UploadInfo> currentUploads = new ConcurrentHashMap<>();

    public static final AtomicInteger count = new AtomicInteger(0);
    public static final Lock bufferLock = new ReentrantLock();

    public static final List<String> getMessageList(String user) {
        messagesRecords.putIfAbsent(user, Collections.synchronizedList(new ArrayList<>()));
        return messagesRecords.get(user);
    }

    public static final List<FileInfo> getFileList(String user) {
        FileList.putIfAbsent(user, Collections.synchronizedList(new ArrayList<>()));
        return FileList.get(user);
    }

    public static int getCount() {
        return count.incrementAndGet();
    }

    public static final List<fileRequest> getFileRequestList(String user) {
        FileRequests.putIfAbsent(user, Collections.synchronizedList(new ArrayList<>()));
        return FileRequests.get(user);
    }

    public static final UploadInfo getUploadInfoList(String user) {
        if(currentUploads.containsKey(user)){
            return currentUploads.get(user);
        }
        else{
            return null;
        }
    }

    public static long getCurrentUsage() {
        long total = 0;
        for (String user : currentUploads.keySet()) {
            UploadInfo u = getUploadInfoList(user);
            total += u.fileSize;
                
            }
        
        return total;
    }

    public static boolean  discardUpload(String user) {
        boolean flag = false;

        UploadInfo uploadInfos = getUploadInfoList(user);
        if (uploadInfos != null) {
              flag = true;
                File f = new File(user + "/" + uploadInfos.fileName);
                if (f.exists()) {
                    f.delete();
                }

            }
        
        currentUploads.remove(user);
        return flag;
    }
}