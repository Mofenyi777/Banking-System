package bank.dao;

/** Gives every test a clean in-memory database. */
final class TestDb {
    private TestDb() { }

    static void fresh() {
        Database.setUrl("jdbc:h2:mem:banktest;DB_CLOSE_DELAY=-1");
        Database.reset();
    }
}
