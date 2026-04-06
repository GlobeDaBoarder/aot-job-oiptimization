package org.experiments.dr.db.job;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ClusterInfoRepository {

    private static final String CLUSTER_INFO_QUERY = """
            SELECT
                @@SERVERNAME AS server_name,
                CASE CAST(DATABASEPROPERTYEX(DB_NAME(), 'Updateability') AS VARCHAR(20))
                    WHEN 'READ_ONLY' THEN 'SECONDARY'
                    ELSE 'PRIMARY'
                END AS replica_role
            """;

    private final JdbcClient jdbcClient;

    public ClusterInfoRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public ClusterInfo queryClusterInfo() {
        return jdbcClient.sql(CLUSTER_INFO_QUERY)
                .query(ClusterInfo.class)
                .single();
    }
}
