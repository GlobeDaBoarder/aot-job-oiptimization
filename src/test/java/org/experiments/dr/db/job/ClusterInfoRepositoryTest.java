package org.experiments.dr.db.job;

import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@MicronautTest
class ClusterInfoRepositoryTest {

    @Inject
    Jdbi jdbi;

    @Test
    void queryClusterInfo_returnsValidResult() {
        ClusterInfoRepository clusterInfoRepository = new ClusterInfoRepository(jdbi);

        ClusterInfo info = clusterInfoRepository.queryClusterInfo();

        assertThat(info.serverName()).isNotBlank();
        assertThat(info.replicaRole()).isEqualTo("PRIMARY");
    }
}
