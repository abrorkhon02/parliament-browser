import helper.rest.RestHandler;

public class Main {
    public static void main(String[] args) throws Exception {

        System.out.println("Seid gegrüßt");

        //Testing REST--------------------------------------------------------------------------------------------------
        RestHandler restHandler = new RestHandler();
        System.out.println("Visit Web Server through: http://localhost:8080/home");
        restHandler.initTest();
    }
}
