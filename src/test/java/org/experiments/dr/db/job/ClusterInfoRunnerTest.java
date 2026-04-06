package org.experiments.dr.db.job;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@ExtendWith(OutputCaptureExtension.class)
class ClusterInfoRunnerTest {

    private static final String SERVER_NAME = "yd1234";
    private static final String REPLICA_ROLE = "PRIMARY";

    @Mock
    ClusterInfoRepository clusterInfoRepository;
    @Mock
    ApplicationArguments applicationArguments;

    @InjectMocks
    ClusterInfoRunner clusterInfoRunner;

    @Test
    void run_queriesDbAndLogs(CapturedOutput logOutput) {
        ClusterInfo primaryServerInfo = new ClusterInfo(SERVER_NAME, REPLICA_ROLE);
        when(clusterInfoRepository.queryClusterInfo())
                .thenReturn(primaryServerInfo);

        clusterInfoRunner.run(applicationArguments);

        verify(clusterInfoRepository, times(1)).queryClusterInfo();

        assertThat(logOutput.getOut())
                .contains("INFO")
                .contains(SERVER_NAME, REPLICA_ROLE);
    }
}
