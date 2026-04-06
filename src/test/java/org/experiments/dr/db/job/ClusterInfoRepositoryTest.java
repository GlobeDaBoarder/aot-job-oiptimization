package org.experiments.dr.db.job;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(TestcontainersConfiguration.class)
class ClusterInfoRepositoryTest {

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void queryClusterInfo_returnsValidResult() {
        ClusterInfoRepository clusterInfoRepository = new ClusterInfoRepository(jdbcClient);

        ClusterInfo info = clusterInfoRepository.queryClusterInfo();

        assertThat(info.serverName()).isNotBlank();
        assertThat(info.replicaRole()).isEqualTo("PRIMARY");
    }
}
