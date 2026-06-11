
package Threading;

public class FileInfo {
    public String fileName;
    public boolean isPublic;
    public String owner;
    public boolean isDownload;

    public FileInfo(String fileName,boolean isPublic, String owner,boolean isDownload){
        this.fileName = fileName;
        this.isPublic = isPublic;
        this.owner = owner;
        this.isDownload = isDownload;
    }

    public String Details(){
        String details = "";
        if(isDownload){
           details += "Downloaded File -> ";
        }
        else{
              details += "Uploaded File -> ";
        }
        details += "File name : " + fileName + (isPublic? " (public)" : " (private)") +  " Owned by : "+ owner ;
        return details;
       
    }
    
}