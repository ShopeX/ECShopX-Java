/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jackson.JsonMixinModuleEntries;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;

/**
 * 小内存启动：跳过 Spring Boot {@link JsonMixinModuleEntries#scan}（本仓未使用 {@code @JsonMixin}）。
 *
 * <p>Demo / Java-only 容器可传 {@code --ecshopx.startup.lean-json-mixin=true}。
 */
@Configuration
@ConditionalOnProperty(prefix = "ecshopx.startup", name = "lean-json-mixin", havingValue = "true")
public class LeanJsonMixinStartupConfiguration {

	private static final String ENTRIES_BEAN_NAME = "jsonMixinModuleEntries";

	@Bean
	static BeanDefinitionRegistryPostProcessor leanJsonMixinEntriesOverride() {
		return new LeanJsonMixinEntriesOverrideProcessor();
	}

	static final class LeanJsonMixinEntriesOverrideProcessor
			implements BeanDefinitionRegistryPostProcessor, PriorityOrdered {

		@Override
		public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
			for (String name : registry.getBeanDefinitionNames()) {
				BeanDefinition bd = registry.getBeanDefinition(name);
				if (!"jsonMixinModuleEntries".equals(bd.getFactoryMethodName())) {
					continue;
				}
				registry.removeBeanDefinition(name);
			}
			if (registry.containsBeanDefinition(ENTRIES_BEAN_NAME)) {
				return;
			}
			RootBeanDefinition replacement = new RootBeanDefinition(JsonMixinModuleEntries.class);
			replacement.setRole(BeanDefinition.ROLE_INFRASTRUCTURE);
			replacement.setInstanceSupplier(() -> JsonMixinModuleEntries.create(builder -> {}));
			registry.registerBeanDefinition(ENTRIES_BEAN_NAME, replacement);
		}

		@Override
		public int getOrder() {
			return Ordered.HIGHEST_PRECEDENCE;
		}
	}
}