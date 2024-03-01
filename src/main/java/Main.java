import database.MongoDBConnectionHandler;

public class Main {
    public static void main(String[] args) {
        System.out.println("Seid gegrüßt");

        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        connectionHandler.getAbgeordnetenCollection();
        connectionHandler.close();
    }
}
