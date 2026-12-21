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

import cn.shopex.ecshopx.companys.domain.Companys;
import cn.shopex.ecshopx.companys.mapper.CompanysMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezeMigrationService;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezeMigrationService.MigrationSummary;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 未完成订单库存迁移：默认关闭，仅在 {@code order.stock-freeze.migration.enabled=true} 时执行。
 *
 * <p>按公司对比未完成占用与各池冻结后补齐差额，可安全重复执行。
 */
@Component
@Order(150)
public class OrderStockFreezeMigrationRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(OrderStockFreezeMigrationRunner.class);

	private final CompanysMapper companysMapper;
	private final OrderStockFreezeMigrationService migrationService;

	@Value("${order.stock-freeze.migration.enabled:false}")
	private boolean migrationEnabled;

	public OrderStockFreezeMigrationRunner(
			CompanysMapper companysMapper, OrderStockFreezeMigrationService migrationService) {
		this.companysMapper = companysMapper;
		this.migrationService = migrationService;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!migrationEnabled) {
			log.info("[stock-freeze-migration] skipped (order.stock-freeze.migration.enabled=false)");
			return;
		}
		List<Companys> companies = companysMapper.selectList(null);
		int companiesTouched = 0;
		int poolsTouched = 0;
		int unitsMigrated = 0;
		int bucketsSkippedUnreadable = 0;
		if (companies != null) {
			for (Companys company : companies) {
				if (company == null || company.getCompanyId() == null || company.getCompanyId() <= 0L) {
					continue;
				}
				long companyId = company.getCompanyId();
				try {
					MigrationSummary summary = migrationService.migrateCompany(companyId);
					if (summary.poolsTouched() > 0) {
						companiesTouched++;
					}
					poolsTouched += summary.poolsTouched();
					unitsMigrated += summary.unitsMigrated();
					bucketsSkippedUnreadable += summary.bucketsSkippedUnreadable();
					log.info(
							"[stock-freeze-migration] companyId={} poolsTouched={} unitsMigrated={} bucketsSkippedUnreadable={}",
							companyId,
							summary.poolsTouched(),
							summary.unitsMigrated(),
							summary.bucketsSkippedUnreadable());
					if (summary.bucketsSkippedUnreadable() > 0) {
						log.error(
								"[stock-freeze-migration] companyId={} bucketsSkippedUnreadable={} unreadable buckets skipped",
								companyId,
								summary.bucketsSkippedUnreadable());
					}
				} catch (RuntimeException ex) {
					log.error("[stock-freeze-migration] companyId={} failed, continue next", companyId, ex);
				}
			}
		}
		log.info(
				"[stock-freeze-migration] finished companiesTouched={} poolsTouched={} unitsMigrated={} bucketsSkippedUnreadable={}",
				companiesTouched,
				poolsTouched,
				unitsMigrated,
				bucketsSkippedUnreadable);
		if (bucketsSkippedUnreadable > 0) {
			log.error(
					"[stock-freeze-migration] finished with bucketsSkippedUnreadable={} unreadable buckets skipped",
					bucketsSkippedUnreadable);
		}
	}
}