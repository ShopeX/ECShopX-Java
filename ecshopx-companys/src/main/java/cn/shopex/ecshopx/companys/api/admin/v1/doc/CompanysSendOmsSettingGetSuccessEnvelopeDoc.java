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
 * 仅 OpenAPI 文档；获取推 OMS 设置成功信封，对应
 * {@code ApiResult.ok(SendOmsSettingRedisService.readZitiSendOms(companyId))}：data 恒 1 键 ziti_send_oms（布尔）。
 * 读 Redis sendOmsSetting:{companyId}：缺失/空白/解析失败 → false；
 * 存储值归一：Boolean true 或字面量 "true"（区分大小写、不 trim）→ true，其余 → false。
 */
@Schema(name = "CompanysSendOmsSettingGetSuccessEnvelope")
public class CompanysSendOmsSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "推 OMS 设置（恒 1 键，CompanysSendOmsSettingGetData）")
	public CompanysSendOmsSettingGetDataDoc data;

	@Schema(name = "CompanysSendOmsSettingGetData")
	public static class CompanysSendOmsSettingGetDataDoc {

		@Schema(description = "自提订单推 OMS 开关（布尔；未设置/读取异常 false）", example = "false")
		public Boolean ziti_send_oms;
	}
}