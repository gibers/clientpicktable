package com.hackpicktable.clientpicktable.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.micrometer.core.aop.CountedAspect;
import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

@Configuration
public class MicrometerConfig {

	@Bean
	public CountedAspect countedAspect(PrometheusMeterRegistry registry) {
		return new CountedAspect(registry);
	}

	@Bean
	public TimedAspect timedAspect(MeterRegistry registry) {
		return new TimedAspect(registry);
	}

	//	@Bean
	//	public PrometheusMeterRegistry configurePrometheusRegistry() {
	//		return new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
	//	}

}
