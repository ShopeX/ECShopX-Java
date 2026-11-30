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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评价状态读写成功信封（读/写分支共用，ApiResult&lt;Object&gt;）。
 * 证据：{@code TradeRateSettingRedisService.rateSetting}（:186-215）：
 * 写分支：归一后 {rate_status:flag} 整键覆盖写 Redis TradeRateSetting:{companyId} 并回显；
 * **序列化/Redis 写异常吞掉（log.error）仍回显**。
 * 读分支：null/空白 → {rate_status:false}；命中对象 → 整 Map 透传（写侧仅 1 布尔键，
 * 遗留/外部写入可引入其余键）；**JSON 解析失败 → 返回 null → ApiResult NON_NULL 省略 data 键**
 * （响应仅 {code:200,msg:"success"}）。Redis 读取异常未捕获 → 500。
 */
@Schema(name = "CompanysTradeRateSettingSuccessEnvelope")
public class CompanysTradeRateSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "评价设置（读缺省/写回显/透传 Map；**读解析失败时整键省略**，响应仅 code/msg）")
	public CompanysTradeRateSettingDataDoc data;

	@Schema(
			name = "CompanysTradeRateSettingData",
			description = "写分支恒 1 键归一回显；读分支透传存储 Map（写侧仅 rate_status 布尔一键，"
					+ "遗留/外部写入可引入其余键）")
	public static class CompanysTradeRateSettingDataDoc {

		@Schema(description = "评价开关（读缺省 false；写回显归一 flag；读透传不归一）", example = "false")
		public Boolean rate_status;
	}
}