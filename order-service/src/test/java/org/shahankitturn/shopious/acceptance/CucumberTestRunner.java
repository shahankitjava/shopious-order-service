package org.shahankitturn.shopious.acceptance;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.ConfigurationParameter;

/**
 * Cucumber test runner for BDD scenarios.
 * <p>
 * Runs all Gherkin feature files from src/test/resources/features/
 * Integration with Spring Boot Test for component testing.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME, value = "pretty")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "org.shahankitturn.demo.shopious_order_service.acceptance.steps")
public class CucumberTestRunner {
}

