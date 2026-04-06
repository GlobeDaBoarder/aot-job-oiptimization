package org.experiments.dr.db.job;

import jakarta.inject.Singleton;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper;

@Singleton
public class ClusterInfoRepository {

    private static final String CLUSTER_INFO_QUERY = """
            SELECT
                @@SERVERNAME AS server_name,
                CASE CAST(DATABASEPROPERTYEX(DB_NAME(), 'Updateability') AS VARCHAR(20))
                    WHEN 'READ_ONLY' THEN 'SECONDARY'
                    ELSE 'PRIMARY'
                END AS replica_role
            """;

    private final Jdbi jdbi;

    public ClusterInfoRepository(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    public ClusterInfo queryClusterInfo() {
        return jdbi.withHandle(handle ->
                handle.createQuery(CLUSTER_INFO_QUERY)
                        .map(ConstructorMapper.of(ClusterInfo.class))
                        .one()
        );
    }
}
