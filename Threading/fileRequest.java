
package Threading;

public class fileRequest {
    public int requestID;
    public String description;
    public String requester;
    public String recipient;


    public fileRequest(int id ,String d, String r1, String r2){
        this.requestID = id;
        this.description = d;
        this.requester =  r1;
        this.recipient = r2;
    }
    
    public void setId(int id){
        requestID = id;
    }

     public String details(){
        String details = "";
    
        details += "request id : " + requestID +" about-->"+description+" from "+ requester  ;
        return details;
       
    }
}