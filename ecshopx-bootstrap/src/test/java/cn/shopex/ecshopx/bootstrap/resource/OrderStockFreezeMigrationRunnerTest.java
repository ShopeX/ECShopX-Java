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

package cn.shopex.ecshopx.bootstrap.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import cn.shopex.ecshopx.companys.domain.Companys;
import cn.shopex.ecshopx.companys.mapper.CompanysMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezeMigrationService;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezeMigrationService.MigrationSummary;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderStockFreezeMigrationRunnerTest {

	@Mock
	private CompanysMapper companysMapper;

	@Mock
	private OrderStockFreezeMigrationService migrationService;

	@Mock
	private ApplicationArguments applicationArguments;

	@InjectMocks
	private OrderStockFreezeMigrationRunner runner;

	private ListAppender<ILoggingEvent> listAppender;
	private Logger runnerLogger;

	@BeforeEach
	void attachLogAppender() {
		ReflectionTestUtils.setField(runner, "migrationEnabled", true);
		listAppender = new ListAppender<>();
		listAppender.start();
		listAppender.list.clear();
		runnerLogger = (Logger) LoggerFactory.getLogger(OrderStockFreezeMigrationRunner.class);
		runnerLogger.addAppender(listAppender);
	}

	@AfterEach
	void detachLogAppender() {
		runnerLogger.detachAppender(listAppender);
		listAppender.stop();
	}

	@Test
	void run_finishedSummaryIncludesBucketsSkippedUnreadableWhenAllReadable() {
		Companys company = new Companys();
		company.setCompanyId(1L);
		when(companysMapper.selectList(null)).thenReturn(List.of(company));
		when(migrationService.migrateCompany(1L)).thenReturn(new MigrationSummary(2, 5, 3, 0));

		runner.run(applicationArguments);

		assertThat(listAppender.list).anyMatch(
				e -> e.getLevel() == Level.INFO
						&& e.getFormattedMessage() != null
						&& e.getFormattedMessage().contains("companyId=1")
						&& e.getFormattedMessage().contains("bucketsSkippedUnreadable=0"));
		assertThat(listAppender.list).anyMatch(
				e -> e.getLevel() == Level.INFO
						&& e.getFormattedMessage() != null
						&& e.getFormattedMessage().contains("finished")
						&& e.getFormattedMessage().contains("bucketsSkippedUnreadable=0"));
		assertThat(listAppender.list).noneMatch(
				e -> e.getLevel() == Level.ERROR
						&& e.getFormattedMessage() != null
						&& e.getFormattedMessage().contains("bucketsSkippedUnreadable"));
	}

	@Test
	void run_logsErrorWhenCompanyHasUnreadableBuckets() {
		Companys company = new Companys();
		company.setCompanyId(7L);
		when(companysMapper.selectList(null)).thenReturn(List.of(company));
		when(migrationService.migrateCompany(7L)).thenReturn(new MigrationSummary(0, 0, 2, 1));

		runner.run(applicationArguments);

		assertThat(listAppender.list).anyMatch(
				e -> e.getLevel() == Level.ERROR
						&& e.getFormattedMessage() != null
						&& e.getFormattedMessage().contains("companyId=7")
						&& e.getFormattedMessage().contains("bucketsSkippedUnreadable=1"));
		assertThat(listAppender.list).anyMatch(
				e -> e.getLevel() == Level.INFO
						&& e.getFormattedMessage() != null
						&& e.getFormattedMessage().contains("companyId=7")
						&& e.getFormattedMessage().contains("bucketsSkippedUnreadable=1"));
		assertThat(listAppender.list).anyMatch(
				e -> e.getLevel() == Level.ERROR
						&& e.getFormattedMessage() != null
						&& e.getFormattedMessage().contains("finished")
						&& e.getFormattedMessage().contains("bucketsSkippedUnreadable=1"));
	}
}