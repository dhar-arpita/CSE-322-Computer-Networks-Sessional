package Threading;

public class UploadInfo {
    String fileId;
    String fileName;
    long fileSize;
    int chunkSize;
    String userName;
    boolean isPublic;
    


    public UploadInfo(String fileId, String fileName, long fileSize, int chunkSize, String userName, boolean isPublic) {
        this.fileId = fileId;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.chunkSize = chunkSize;
        this.userName = userName;
        this.isPublic = isPublic;
        
    }
    
}