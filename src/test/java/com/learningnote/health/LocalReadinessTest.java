package com.learningnote.health;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.net.URI;
import java.net.http.*;
import java.sql.*;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.availability.*;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class LocalReadinessTest {
    @Test
    void disabledByDefault() {
        new ApplicationContextRunner().withUserConfiguration(LocalReadiness.class)
                .run(context -> assertThat(context).doesNotHaveBean(LocalReadiness.class));
    }

    @Test
    void servesOnlyReadinessOnLoopback() throws Exception {
        ApplicationAvailability availability = mock(ApplicationAvailability.class);
        DataSource db = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        LocalReadiness probe = new LocalReadiness(availability, db, 0);
        probe.start();
        try {
            assertThat(probe.address().getAddress().getHostAddress()).isEqualTo("127.0.0.1");
            String url = "http://127.0.0.1:" + probe.address().getPort() + "/ready";
            assertThat(get(url).statusCode()).isEqualTo(503);
            verifyNoInteractions(db);
            when(availability.getReadinessState()).thenReturn(ReadinessState.ACCEPTING_TRAFFIC);
            when(db.getConnection()).thenReturn(connection);
            when(connection.isValid(2)).thenReturn(true);
            var healthy = get(url);
            assertThat(healthy.statusCode()).isEqualTo(200);
            assertThat(healthy.body()).isEqualTo("{\"status\":\"UP\"}");
            verify(connection).close();
            when(db.getConnection()).thenThrow(new SQLException("internal diagnostic"));
            var failed = get(url);
            assertThat(failed.statusCode()).isEqualTo(503);
            assertThat(failed.body()).isEqualTo("{\"status\":\"DOWN\"}");
            assertThat(get(url + "/extra").statusCode()).isEqualTo(404);
        } finally {
            probe.stop();
        }
    }

    private HttpResponse<String> get(String url) throws Exception {
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
