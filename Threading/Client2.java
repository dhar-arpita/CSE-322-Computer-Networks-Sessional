package Threading;

import java.net.Socket;
import java.util.*;
import java.io.*;

public class Client2 {
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Socket socket = new Socket("localhost", 6666);
        System.out.println("Connection established");
        System.out.println("Remote port: " + socket.getPort());
        System.out.println("Local port: " + socket.getLocalPort());

        Scanner sc = new Scanner(System.in);
        String name = "";

        // buffers
        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        while (true) {
           

            String msg = (String) in.readObject();
            System.out.println(msg);
            if (msg.contains("username")) {
                name = sc.nextLine();
                out.writeObject(name);
                out.flush();

            }
            if (msg.contains("Accepted")) {

                while (true) {
                    System.out.println("What do u want to do now?");
                    System.out.print(">");
                    String message = sc.nextLine();

                    // showing list of users
                    if (message.equalsIgnoreCase("list")) {

                        out.writeObject(message);
                        out.flush();
                        System.out.println("Online Users:");

                        while (true) {
                            String response = (String) in.readObject();
                            if (response.contains("done")) {
                                break;
                            }
                            System.out.println(response);

                        }
                    }

                    // Requesting a file
                    else if (message.equalsIgnoreCase("File Request")) {

                        System.out.print("whom do u want to sent request?  Or All >");
                        String recipient = sc.nextLine();
                        System.out.println("Write your desired file description......");
                        String des = sc.nextLine();
                        String a = "FileReq:" + recipient + ":" + des;
                        out.writeObject(a);
                        out.flush();

                        System.out.println((String) in.readObject());

                    }

                    // showing unread messages
                    else if (message.equalsIgnoreCase("Show Messages")) {
                        out.writeObject(message);
                        out.flush();
                        System.out.println("Your unread messages here :");
                        while (true) {
                            String response = (String) in.readObject();
                            if (response.contains("done")) {
                                break;
                            }
                            System.out.println(response);

                        }

                    }

                    // showing own files
                    else if (message.equalsIgnoreCase("My files")) {
                        out.writeObject(message);
                        out.flush();
                        System.out.println("Files are:");
                        while (true) {
                            String response = (String) in.readObject();
                            if (response.contains("done")) {
                                break;
                            }
                            System.out.println(response);
                        }
                    }

                    // showing other files
                    else if (message.equalsIgnoreCase("Other files")) {
                        out.writeObject(message);
                        out.flush();
                        System.out.println("Showing other users files:");
                        while (true) {
                            String response = (String) in.readObject();
                            if (response.contains("done")) {
                                break;
                            }
                            System.out.println(response);
                        }
                    }

                    // Downloading a file
                    else if (message.equalsIgnoreCase("Download File")) {

                        System.out.print("Enter owner userName >");
                        String recipient = sc.nextLine();
                        System.out.print("Enter File name >");
                        String Filename = sc.nextLine();
                        String s = "DownloadFile:" + recipient + ":" + Filename;

                        out.writeObject(s);
                        out.flush();

                        Object reply =  in.readObject();

                        if (reply instanceof String ) {

                            if(((String) reply).equalsIgnoreCase("Success...")){

                          

                            final String userFolder = name;
                            File uploadDir = new File(userFolder + "/Downloaded");
                            if (!uploadDir.exists()) {
                                uploadDir.mkdirs();
                            }

                            FileOutputStream f = new FileOutputStream(userFolder + "/Downloaded/" + Filename);

                            while (true) {
                                Object obj = in.readObject();

                                if (obj instanceof String && ((String) obj).equalsIgnoreCase("DownLoad Completed")) {
                                    System.out.println((String) obj);
                                    break;
                                }

                                if(obj instanceof byte[]){

                                byte[] chunk = (byte[]) obj;
                                f.write(chunk);
                                }

                            }
                            f.close();

                        }
                        else {
                            System.out.println(reply);
                        }
                     } 

                    }

                    // uploading a file
                    else if (message.equalsIgnoreCase("Upload file")) {
                        System.out.println("Enter the file path");
                        System.out.print(">");
                        String path = sc.nextLine();

                        File file = new File(path);
                        if (!file.exists()) {
                            System.out.println("File does not exist");
                            continue;
                        }

                        System.out.print("(private/public) >");
                        String privacy = sc.nextLine();

                        boolean isPublic = privacy.equalsIgnoreCase("public");
                        int id = -1;
                        System.out.print("Is it uploaded for a request[[y/n]?>>");
                        String reply = sc.nextLine();
                        if (reply.equalsIgnoreCase("y")) {
                            isPublic = true;
                            System.out.print("enter the request Id-->");
                            id = sc.nextInt();
                            sc.nextLine();

                        }
                        String fileName = file.getName();
                        long fileSize = file.length();

                        String req = "UploadReq:" + fileName + ":" + fileSize + ":" + isPublic + ":" + id;
                        out.writeObject(req);
                        out.flush();

                        String response = (String) in.readObject();

                        if (response.startsWith("Success")) {
                            String[] parts = response.split(":");
                            int chunkSize = Integer.parseInt(parts[1]);
                            String fileID = parts[2];

                            FileInputStream f = new FileInputStream(file);
                            byte[] buffer = new byte[chunkSize];
                            int bytes;

                            while ((bytes = f.read(buffer)) > 0) {
                                byte[] chunk = Arrays.copyOf(buffer, bytes);

                                out.writeObject(chunk);
                                out.flush();

                                String rep = (String) in.readObject();
                                if (rep.startsWith("ACK")) {
                                    System.out.println(rep);
                                }

                            }

                            f.close();

                            out.writeObject("Done uploading of the file " + fileName);
                            out.flush();

                        } else {
                            System.out.println(response);
                        }

                    }

                    // Showing file request Details
                    else if (message.equalsIgnoreCase("Show fileRequests")) {
                        out.writeObject(message);
                        out.flush();
                        System.out.println("File Requests:");
                        while (true) {
                            String response = (String) in.readObject();
                            if (response.contains("done")) {
                                break;
                            }
                            System.out.println(response);
                        }
                    }

                    //viewing own history
                    else if (message.equalsIgnoreCase("History")) {
                        out.writeObject(message);
                        out.flush();
                        System.out.println("Your Activity History:");
                        while (true) {
                            String response = (String) in.readObject();
                            if (response.contains("done")) {
                                break;
                            }
                            System.out.println(response);
                        }
                    }
                    else if (message.equalsIgnoreCase("logout")) {
                        out.writeObject(message);
                        out.flush();
                        System.out.println("Exiting...");
                        
                        break;
                    }
                    // for invalid commands
                    else {
                        out.writeObject(message);
                        out.flush();

                        String res = (String) in.readObject();
                        System.out.println(res);
                    }
                }

                System.out.println("Logged out successfully.Try again with your username" );
                System.out.print(">" );
            }
        }
    }

}