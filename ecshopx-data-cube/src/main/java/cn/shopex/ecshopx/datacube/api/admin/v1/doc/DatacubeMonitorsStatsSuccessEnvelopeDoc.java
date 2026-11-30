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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

/**
 * 仅 OpenAPI 文档；监控页面来源统计成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", result))}（SourcesMonitorsController:736），
 * data 恒 2 键 stats_total（汇总 9 键）+ stats_list（来源行 13 键，source_id 升序）。
 * 证据：{@code MonitorsStatsService.buildStats}:81-193。
 * PV/UV/会员访客/注册/进店来自 Redis（datecube_tracklog），支付笔数/金额来自订单聚合；
 * conversion_rate = payNum*100/uv（2 位 + 全角％，uv=0 → "0%"）。
 */
@Schema(name = "DatacubeMonitorsStatsSuccessEnvelope")
public class DatacubeMonitorsStatsSuccessEnvelopeDoc {

	@Schema(description = "统计数据（Dingo 信封，仅 data 键）")
	public DatacubeMonitorsStatsDataDoc data;

	@Schema(name = "DatacubeMonitorsStatsData")
	public static class DatacubeMonitorsStatsDataDoc {

		@Schema(description = "汇总统计（恒 9 键）")
		public DatacubeMonitorsStatsTotalDoc stats_total;

		@Schema(description = "来源统计行（source_id 升序；行恒 13 键；无关联 → []）")
		public List<DatacubeMonitorsStatsRowDoc> stats_list;
	}

	@Schema(name = "DatacubeMonitorsStatsTotal", description = "汇总统计（恒 9 键）")
	public static class DatacubeMonitorsStatsTotalDoc {

		@Schema(description = "总 PV", example = "100")
		public Long total_pv;

		@Schema(description = "总 UV", example = "50")
		public Long total_uv;

		@Schema(description = "总游客数（UV - 会员访客）", example = "30")
		public Long total_visitor;

		@Schema(description = "总会员访客数", example = "20")
		public Long total_member_visitor;

		@Schema(description = "总支付笔数", example = "5")
		public Long total_pay_num;

		@Schema(description = "总支付金额（BigDecimal）", example = "100.00")
		public BigDecimal total_pay_amount;

		@Schema(description = "总注册数（Redis 汇总）", example = "3")
		public Long total_register_num;

		@Schema(description = "总进店数（Redis 汇总）", example = "8")
		public Long total_entries_num;

		@Schema(description = "总转化率（payNum*100/uv，2 位 + 全角％；uv=0 → \"0%\"）", example = "10.00％")
		public String total_conversion_rate;
	}

	@Schema(name = "DatacubeMonitorsStatsRow", description = "来源统计行（恒 13 键）")
	public static class DatacubeMonitorsStatsRowDoc {

		@Schema(description = "监控 id（JDBC 数值）", example = "1")
		public Long monitor_id;

		@Schema(description = "来源 id（JDBC 数值）", example = "1")
		public Long source_id;

		@Schema(description = "公司 id（JDBC 数值）", example = "1")
		public Long company_id;

		@Schema(description = "来源名称（关联 Sources 回填，null 归 \"\"）", example = "扫码")
		public String source_name;

		@Schema(description = "注册数（Redis）", example = "1")
		public Long register_num;

		@Schema(description = "进店数（Redis）", example = "2")
		public Long entries_num;

		@Schema(description = "PV（Redis）", example = "20")
		public Long total_pv;

		@Schema(description = "UV（Redis）", example = "10")
		public Long total_uv;

		@Schema(description = "会员访客数（Redis）", example = "4")
		public Long total_member_visitor;

		@Schema(description = "游客数（UV - 会员访客）", example = "6")
		public Long total_visitor;

		@Schema(description = "支付笔数（订单聚合）", example = "1")
		public Long total_pay_num;

		@Schema(description = "支付金额（订单聚合 BigDecimal）", example = "20.00")
		public BigDecimal total_pay_amount;

		@Schema(description = "转化率（payNum*100/uv，2 位 + 全角％；uv=0 → \"0%\"）", example = "10.00％")
		public String conversion_rate;
	}
}