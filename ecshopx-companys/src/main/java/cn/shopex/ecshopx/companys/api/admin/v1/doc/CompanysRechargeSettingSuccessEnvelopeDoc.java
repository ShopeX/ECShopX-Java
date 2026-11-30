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
 * 仅 OpenAPI 文档；储值功能状态读写成功信封，对应
 * {@code ApiResult.ok(RechargeSettingRedisService.handle(companyId, merged))}：data 恒 1 键 recharge_status（布尔）。
 * 读分支：Redis PresaleRechargeSetting:{companyId} 缺失/空白/解析失败 → **true**（缺省开启）；
 * 存储值归一：Boolean 原样 / String 仅字面量 "false" → false（不 trim，"0" → true）/ Number 非 0 → true / 其他 → true。
 * 写分支整键覆盖写 Redis（无 TTL；序列化/写入异常吞掉仍返回归一值）。
 */
@Schema(name = "CompanysRechargeSettingSuccessEnvelope")
public class CompanysRechargeSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "储值功能开关状态（恒 1 键，CompanysRechargeSettingData）")
	public CompanysRechargeSettingDataDoc data;

	@Schema(name = "CompanysRechargeSettingData")
	public static class CompanysRechargeSettingDataDoc {

		@Schema(description = "储值功能开关（布尔；未设置/读取异常 true；写入后为归一值）", example = "true")
		public Boolean recharge_status;
	}
}