package org.experiments.dr.db.job;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    private static final MSSQLServerContainer mssql =
            new MSSQLServerContainer(MSSQLServerContainer.IMAGE + ":latest")
                    .acceptLicense()
                    .withReuse(true);

    @Bean
    @ServiceConnection
    MSSQLServerContainer sqlServerContainer() {
        return mssql;
    }
}
