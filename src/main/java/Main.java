
import database.MongoDBDataManager;
import helper.rest.RestHandler;

import database.MongoDBConnectionHandler;


public class Main {
    public static void main(String[] args) throws Exception {

        System.out.println("Seid gegrüßt");

        //Testing REST--------------------------------------------------------------------------------------------------
        RestHandler restHandler = new RestHandler();
        System.out.println("Visit Web Server through: http://localhost:8080/home");

        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);
        connectionHandler.getAbgeordnetenCollection();
//        dataManager.createAdminUser("asimov", "123456");
        restHandler.init(dataManager);
    }
}
