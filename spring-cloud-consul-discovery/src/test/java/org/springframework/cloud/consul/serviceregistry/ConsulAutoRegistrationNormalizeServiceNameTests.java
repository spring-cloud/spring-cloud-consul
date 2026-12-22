/*
 * Copyright 2013-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.cloud.consul.serviceregistry;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.cloud.client.serviceregistry.AutoServiceRegistrationProperties;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.cloud.commons.util.InetUtilsProperties;
import org.springframework.cloud.consul.discovery.ConsulDiscoveryProperties;
import org.springframework.cloud.consul.discovery.HeartbeatProperties;
import org.springframework.cloud.consul.model.http.agent.NewService;
import org.springframework.context.support.StaticApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@code spring.cloud.consul.discovery.normalize-service-name}.
 *
 * @author Kartik Rathi
 */
class ConsulAutoRegistrationNormalizeServiceNameTests {

	private ConsulDiscoveryProperties properties;

	@BeforeEach
	void setUp() {
		this.properties = new ConsulDiscoveryProperties(new InetUtils(new InetUtilsProperties()));
		this.properties.setHostname("myhost");
		this.properties.setServiceName("users/v1/profile");
		this.properties.setInstanceId("users/v1/profile-1");
		this.properties.setManagementPort(4452);
	}

	@Test
	void serviceNameIsNormalizedByDefault() {
		NewService service = registration().getService();

		assertThat(service.getName()).isEqualTo("users-v1-profile");
		assertThat(service.getId()).isEqualTo("users-v1-profile-1");
	}

	@Test
	void serviceNameIsKeptWhenNormalizationIsDisabled() {
		this.properties.setNormalizeServiceName(false);

		NewService service = registration().getService();

		assertThat(service.getName()).isEqualTo("users/v1/profile");
		assertThat(service.getId()).isEqualTo("users-v1-profile-1");
	}

	@Test
	void managementServiceNameIsNormalizedByDefault() {
		NewService management = managementRegistration().getService();

		assertThat(management.getName()).isEqualTo("users-v1-profile-management");
		assertThat(management.getId()).isEqualTo("users-v1-profile-1-management");
	}

	@Test
	void managementServiceNameIsKeptWhenNormalizationIsDisabled() {
		this.properties.setNormalizeServiceName(false);

		NewService management = managementRegistration().getService();

		assertThat(management.getName()).isEqualTo("users/v1/profile-management");
		assertThat(management.getId()).isEqualTo("users-v1-profile-1-management");
	}

	private ConsulAutoRegistration registration() {
		return ConsulAutoRegistration.registration(new AutoServiceRegistrationProperties(), this.properties,
				new StaticApplicationContext(), Collections.emptyList(), Collections.emptyList(),
				new HeartbeatProperties());
	}

	private ConsulAutoRegistration managementRegistration() {
		return ConsulAutoRegistration.managementRegistration(new AutoServiceRegistrationProperties(), this.properties,
				new StaticApplicationContext(), Collections.emptyList(), new HeartbeatProperties());
	}

}
