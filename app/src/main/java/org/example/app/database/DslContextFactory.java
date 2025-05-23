package org.example.app.database;

import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.conf.Settings;
import org.jooq.impl.DSL;

import java.sql.DriverManager;
import java.sql.SQLException;

public class DslContextFactory {

    public static final DSLContext dslContext;

    // create dslcontext with user, password and connection
    // dslcontext is used to create queries
    // static block of class initializing
    static {
        try {
            dslContext = DSL.using(
                    DriverManager.getConnection("jdbc:postgresql://localhost:5432/test_database", "postgres", "Swanooh13"),
                    SQLDialect.POSTGRES,
                    new Settings().withMapRecordComponentParameterNames(true));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
