package org.experiments.dr.db.job;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClusterInfoRunnerTest {

    private static final String SERVER_NAME = "yd1234";
    private static final String REPLICA_ROLE = "PRIMARY";

    @Mock
    ClusterInfoRepository clusterInfoRepository;

    @InjectMocks
    ClusterInfoRunner clusterInfoRunner;

    @Test
    void run_queriesDbAndLogs() {
        var logger = (Logger) LoggerFactory.getLogger(ClusterInfoRunner.class);
        var listAppender = new ListAppender<ILoggingEvent>();
        listAppender.start();
        logger.addAppender(listAppender);

        ClusterInfo primaryServerInfo = new ClusterInfo(SERVER_NAME, REPLICA_ROLE);
        when(clusterInfoRepository.queryClusterInfo())
                .thenReturn(primaryServerInfo);

        clusterInfoRunner.run();

        verify(clusterInfoRepository, times(1)).queryClusterInfo();

        assertThat(listAppender.list).hasSize(1);
        assertThat(listAppender.list.getFirst().getLevel().toString()).isEqualTo("INFO");
        assertThat(listAppender.list.getFirst().getFormattedMessage())
                .contains(SERVER_NAME, REPLICA_ROLE);
    }
}
