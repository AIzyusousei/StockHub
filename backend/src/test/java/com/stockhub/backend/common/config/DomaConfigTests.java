package com.stockhub.backend.common.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.seasar.doma.jdbc.Config;
import org.seasar.doma.jdbc.builder.SelectBuilder;
import org.seasar.doma.jdbc.builder.UpdateBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class DomaConfigTests {

    @Autowired
    private Config config;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void domaUsesSpringTransactionAndRollsBack() {
        jdbc.execute("create table transaction_probe (id integer primary key)");
        var transaction = new TransactionTemplate(transactionManager);

        assertThrows(IllegalStateException.class, () -> transaction.executeWithoutResult(status -> {
            var insert = UpdateBuilder.newInstance(config);
            insert.sql("insert into transaction_probe (id) values (1)");
            insert.execute();
            assertEquals(1, jdbc.queryForObject("select count(*) from transaction_probe", Integer.class));
            throw new IllegalStateException("rollback");
        }));

        var select = SelectBuilder.newInstance(config);
        select.sql("select count(*) from transaction_probe");
        assertEquals(0, select.getScalarSingleResult(Integer.class));
    }
}
