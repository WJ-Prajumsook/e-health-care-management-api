package org.wj.prajumsook.ehealthcare.resource;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.HashMap;
import java.util.Map;

public class TestContainerResource implements QuarkusTestResourceLifecycleManager {

  private static final PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:13")
      .withDatabaseName("appointment_db")
      .withUsername("quarkus_user")
      .withPassword("quarkus_pass");

  @Override
  public Map<String, String> start() {
    db.start();
    Map<String, String> config = new HashMap<>();
    config.put("quarkus.datasource.jdbc.url", db.getJdbcUrl());
    config.put("quarkus.datasource.username", db.getUsername());
    config.put("quarkus.datasource.password", db.getPassword());
    return config;
  }

  @Override
  public void stop() {
    db.stop();
  }

}
