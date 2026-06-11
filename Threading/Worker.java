package Threading;

import java.net.ServerSocket;
import java.net.Socket;
import java.nio.channels.FileLock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;
import java.util.concurrent.locks.*;

public class Worker extends Thread {
    Socket socket;
    String userName;
    Lock fileLock = new ReentrantLock();

    public Worker(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        // buffers
        try {
            ObjectOutputStream out = new ObjectOutputStream(this.socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(this.socket.getInputStream());

            
            

            out.writeObject("Enter your username : ");
            String line = (String) in.readObject();

            if (line == null) {
                socket.close();
                return;
            }

            String user[] = line.trim().split("\\s+");

            if (user.length > 1) {
                out.writeObject("Invalid Username\n");
                out.flush();
                socket.close();
                return;
            }

            String name = user[0];

            if (state.connectedOnline.containsKey(name)) {

                out.writeObject("There exists a user using this name..try again with different name\n");
                out.flush();
                socket.close();
                return;
            }

            this.userName = name;
            state.connectedOnline.put(userName, this);
            state.Users.add(userName);
            System.out.println("A new user has connected with name: " + userName);
            out.writeObject("Connection Accepted..You are connected now\n");

            out.flush();

            File userFile = new File(userName);
            if (!userFile.exists()) {
                userFile.mkdir();
            }

            File logile = new File(userFile, "logfile.txt");
            if (!logile.exists()) {
                logile.createNewFile();
            }

            System.out.println("A server Storage has been created for " + userName);

            while (true) {

                String input = (String) in.readObject();
                if (input == null) {
                    break;
                }

                else if (input.trim().equalsIgnoreCase("list")) {
                    System.out.println("Showing connected clients of Server to " + userName);
                    ShowConnectedCLients(out);
                }

                else if (input.trim().equalsIgnoreCase("Logout")) { 
                    out.writeObject("Disconnected from the server\n");
                    out.flush();
                    break;
                }

                else if (input.startsWith("FileReq")) {
                    String[] parts = input.split(":", 3);
                    String recipient = parts[1];
                    String des = parts[2];

                    sendFileRequest(recipient, des, out);

                }

                else if (input.equalsIgnoreCase("Show Messages")) {
                    System.out.println("Showing unread messages of " + userName);
                    ShowMessages(out);

                }

                else if (input.equalsIgnoreCase("My files")) {
                    System.out.println("Listing the files of " + userName);
                    ShowOwnFiles(out);
                }

                else if (input.equalsIgnoreCase("other files")) {
                    System.out.println("Listing the files of other Cilents for " + userName);
                    ShowOtherFiles(out);
                }

                else if (input.startsWith("DownloadFile")) {
                    String[] parts = input.split(":", 3);

                    List<FileInfo> files = state.getFileList(parts[1]);
                    boolean successful = false;
                    //String Filename = "";

                        synchronized(files){
                        boolean found = false;
                        for (FileInfo f : files) {
                            if (f.fileName.equalsIgnoreCase(parts[2])) {
                                found = true;
                                if (!parts[1].equalsIgnoreCase(userName) && !f.isPublic) {
                                    try {
                                        writeInLog(
                                                "Downloading failed for file :" + f.fileName + " due to being private");
                                        out.writeObject("This file is not public....Downloading File Abort");
                                        out.flush();
                                        break;
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }

                                else if ((!parts[1].equalsIgnoreCase(userName) && f.isPublic)
                                        || parts[1].equalsIgnoreCase(userName)) {
                                    
                                if(downloadFile(f, out)){successful = true; break;}
                                //state.getFileList(userName).add(new FileInfo(f.fileName, false, f.owner, true));
                                 
                                  
                                }
                            }

                           

                        }

                          if (!found) {
                            writeInLog("Downloading failed for file :" + parts[2] + " due to no such file found");
                            out.writeObject("No such file found for downloading..u can request to the recipient");
                            out.flush();
                            continue;
                        
                    }

                       

                    }

                    if(successful){
                        state.getFileList(userName).add(new FileInfo(parts[2], false, parts[1], true));
                    }

                    

                    


                }

                else if (input.startsWith("UploadReq")) {
                    String[] parts = input.split(":", 5);
                    String fileName = parts[1];
                    Long fileSize = Long.parseLong(parts[2]);
                    boolean isPublic = Boolean.parseBoolean(parts[3]);
                    int requestId = Integer.parseInt(parts[4]);

                    // if this is a response to a file request
                    if (requestId != -1) {

                        boolean fileExists = false;

                        List<fileRequest> fr = state.getFileRequestList(userName);

                        synchronized (fr) {

                            for (fileRequest f : fr) {
                                if (f.requestID == requestId) {
                                    fileExists = true;
                                    break;
                                }
                            }
                        }

                        if (!fileExists) {
                            out.writeObject("Invalid file request");
                            out.flush();
                            writeInLog("Uploading " + fileName + " is failed due to invalid file request");
                            continue;
                        }

                    }

                    handleUpload(fileName, fileSize, isPublic, requestId, out, in);

                }

                else if (input.equalsIgnoreCase("Show fileRequests")) {
                    List<fileRequest> files = state.getFileRequestList(userName);

                    if (!files.isEmpty()) {

                        synchronized (files) {
                            for (fileRequest fr : files) {
                                out.writeObject(fr.details());
                                out.flush();
                            }
                            out.writeObject("done");
                            out.flush();

                        }
                    } else {
                        out.writeObject("Currently you have no request for any file");
                        out.flush();
                    }

                }
                else if(input.equalsIgnoreCase("history")){
                    String FileName = userName + "/logfile.txt";
                    fileLock.lock();

                    try {
                        BufferedReader br = new BufferedReader(new FileReader(FileName));
                        String linee;
                        while ((linee = br.readLine()) != null) {
                            out.writeObject(linee);
                            out.flush();
                        }
                        out.writeObject("done");
                        out.flush();
                        br.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {

                        fileLock.unlock();
                    }

                }

                else {
                   

                    out.writeObject("you have entered invalid command\n");
                    out.flush();
                }

            }

        
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try {
                if (userName != null) {
                    if(state.discardUpload(userName)){
                    writeInLog("Uploading of incomplete files discarded for user:" + userName);
                    }
                    state.connectedOnline.remove(userName);

                }
                socket.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

 

    private void ShowConnectedCLients(ObjectOutputStream out) {

        synchronized(state.Users){

        for (String u : state.Users) {
            try {
                
                String name = u;

                if (state.connectedOnline.containsKey(u)) {
                    name += "(online)";
                }
                out.writeObject(name);
                out.flush();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
        try {
            out.writeObject("done");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendFileRequest(String recipient, String des, ObjectOutputStream out) {

     
        if (recipient.equalsIgnoreCase("ALL")) {
            for (String r : state.Users) {

                if (r.equalsIgnoreCase(userName)) {
                    continue;
                }

                List<fileRequest> req = state.getFileRequestList(r);
                int id = state.getCount();
                synchronized (req) {

                    fileRequest f = new fileRequest(id, des, userName, r);
                    req.add(f);

                }

                List<String> messageList = state.getMessageList(r);
                synchronized (messageList) {
                    messageList
                            .add("A file has been requested to u by " + userName + " Request ID:" + id + "-->" + des);
                }

            }
        } else {

            List<fileRequest> req = state.getFileRequestList(recipient);
            int id = state.getCount();
            synchronized (req) {

                fileRequest f = new fileRequest(id, des, userName, recipient);
                req.add(f);
            }
            List<String> messageList = state.getMessageList(recipient);
            synchronized (messageList) {

                messageList.add("A file has been requested to u by " + userName + " Request ID:" + id + "-->" + des);
            }
        }

        try {

            out.writeObject("File request sent successfully\n");
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void ShowMessages(ObjectOutputStream out) {
        List<String> messages = state.getMessageList(userName);

        synchronized (messages) {

            try {
                if (messages.isEmpty()) {

                    out.writeObject("You have no unread messages....");

                }

                else {

                    for (String m : messages) {

                        out.writeObject(m);
                        out.flush();

                    }

                }
                out.writeObject("done");
                out.flush();
                messages.clear();

            } catch (Exception e) {
                e.printStackTrace();
            }

        }

    }

    private void ShowOwnFiles(ObjectOutputStream out) {
      
        List<FileInfo> myfiles = state.getFileList(userName);

        synchronized (myfiles) {
            try {
                for (FileInfo f : myfiles) {
                    out.writeObject(f.Details());
                    out.flush();
                }

                out.writeObject("done");
                out.flush();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    private void ShowOtherFiles(ObjectOutputStream out) {

        try {
            for (String u : state.Users) {

                if (u.equals(userName)) {
                    continue;
                }
                out.writeObject("Files of user: " + u);
                out.flush();

                List<FileInfo> files = state.getFileList(u);
                synchronized (files) {
                    for (FileInfo f : files) {

                        if (f.isPublic) {
                            out.writeObject(f.Details());
                            out.flush();
                        }
                    }
                }
            }

            out.writeObject("done");
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private boolean downloadFile(FileInfo File, ObjectOutputStream out) {

        File file = new File(File.owner + "/Uploaded/" + File.fileName);
        boolean successful = false;

        
       try{
        if (!file.exists()) {
           
             
                out.writeObject(File.fileName + " is not existed anymore......");
                out.flush();
                writeInLog("downloading " + File.fileName + " is failed..wait for the recipient to upload the file");
                return successful;
            } 

        
            

                out.writeObject("Success...");
                out.flush();

                FileInputStream f = new FileInputStream(file);
                byte[] buffer = new byte[state.MAX_CHUNK_SIZE];
                int bytes;

                while ((bytes = f.read(buffer)) > 0) {
                    out.writeObject(Arrays.copyOf(buffer, bytes));
                    out.flush();
                }

                out.writeObject("DownLoad Completed");
                out.flush();

                writeInLog("downloading " + File.fileName + "  is successful from " + File.owner);
                successful = true;


               
            } catch (Exception e) {
                e.printStackTrace();
            }

            return successful;
        }

    

    private void handleUpload(String fileName, Long fileSize, boolean isPublic, int requestId, ObjectOutputStream out,
            ObjectInputStream in) {

        String fileId = UUID.randomUUID().toString();
     
        int chunk=0;

        File uploadDir = new File(userName + "/Uploaded");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }


        boolean flag = false;
        state.bufferLock.lock();

        try {
            long curr = state.getCurrentUsage();
            if (curr + fileSize > state.MAX_BUFFER_SIZE) {
                out.writeObject("Server buffer limit exceeded...Upload Abort");
                out.flush();
                writeInLog("Uploading " + fileName + " is failed due to insufficient server buffer");
                
                
            }
            else{
                flag = true;
            

            chunk = state.MIN_CHUNK_SIZE + new Random().nextInt(state.MAX_CHUNK_SIZE - state.MIN_CHUNK_SIZE);

            UploadInfo ui = new UploadInfo(fileId, fileName, fileSize, chunk, userName, isPublic);

            state.currentUploads.putIfAbsent(userName, ui);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return;
        } finally {
            state.bufferLock.unlock();
        }
        if(!flag){
            return;
        }

        try {
            out.writeObject("Success:" + chunk + ":" + fileId);
            out.flush();

            long total = 0;
        

            
            File file = new File(userName + "/Uploaded/" + fileName);

            FileOutputStream f = new FileOutputStream(file);

            while (true) {
                Object ob = in.readObject();
                if (ob instanceof String && ((String) ob).startsWith("Done")) {
                    System.out.println((String) ob);
                    break;

                }

                byte[] bytes = (byte[]) ob;
                f.write(bytes);

                total += bytes.length;
                

                out.writeObject("ACK: a chunk  has just received..Total bytes received till now:" + total );
                out.flush();

            }

            f.close();
            if (total != fileSize) {
                file.delete();
                writeInLog("Uploading " + fileName + " is failed due to curruption in transmission");
            }

            else {

                List<FileInfo> fileList = state.getFileList(userName);
                synchronized (fileList) {
                    fileList.add(new FileInfo(fileName, isPublic, userName, false));
                }

                writeInLog("Uploading " + fileName + " is successful");

                if (requestId != -1) {

                    SendNotification(requestId, fileName);
                }
            }

            state.currentUploads.remove(userName);

            
        } catch (Exception e) {
            e.printStackTrace();
        }

        
    }

    private void SendNotification(int requestID, String fileName) {

        for (String user : state.Users) {
            List<fileRequest> requests = state.getFileRequestList(user);

            synchronized (requests) {
                Iterator<fileRequest> it = requests.iterator();

                while (it.hasNext()) {

                    fileRequest fr = it.next();

                    if (fr.requestID == requestID) {
                        List<String> messages = state.getMessageList(fr.requester);
                        synchronized (messages) {
                            messages.add(
                                    "The file you requested '" + fr.description + "' has been uploaded by "
                                            + fr.recipient + " with filename : " + fileName);
                        }

                        it.remove();
                    }
                }
            }
        }

    }

    private void writeInLog(String message) {
        String FileName = userName + "/logfile.txt";
        fileLock.lock();

        try {
            LocalDateTime myObj = LocalDateTime.now();

            DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

            String formattedDate = myObj.format(myFormatObj);

            FileWriter fw = new FileWriter(FileName, true);
            fw.write("-->" + message + "***" + formattedDate + "\n");

            fw.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {

            fileLock.unlock();
        }

    }

}