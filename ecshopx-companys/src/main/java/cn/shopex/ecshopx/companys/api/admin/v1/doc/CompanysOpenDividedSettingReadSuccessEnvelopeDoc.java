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
 * 仅 OpenAPI 文档；保存店铺隔离白名单**读回显分支**成功信封（open_distributor_divided 缺失/null 时）：
 * {@code ApiResult.ok(getOpenDistributorDivided(companyId))}。
 * 无值/空白/非对象根/open_distributor_divided 缺失或非对象 → 默认 {status:false,template_id:0}；
 * 命中对象时内层键透传 + status 恒有归一布尔（仅非空字符串 "true" 忽略大小写→true）。
 * Redis 读取/解析异常 → ResourceException「店铺隔离白名单设置读写失败」（HTTP 200+422）。
 */
@Schema(name = "CompanysOpenDividedSettingReadSuccessEnvelope")
public class CompanysOpenDividedSettingReadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "读回显配置（status 恒有；缺省 {status:false,template_id:0}；"
					+ "命中存储时内层其余键透传——键名由写入方决定，原样返回）")
	public CompanysOpenDividedSettingReadDataDoc data;

	@Schema(name = "CompanysOpenDividedSettingReadData")
	public static class CompanysOpenDividedSettingReadDataDoc {

		@Schema(
				description = "店铺隔离开关（恒布尔：存储内层 status 仅非空字符串 \"true\"（忽略大小写）→true，"
						+ "其余含布尔/数值/缺失→false）",
				example = "false")
		public Boolean status;

		@Schema(
				description = "模板 ID（缺省默认 0；命中存储时原值透传，类型随存储）",
				example = "0")
		public Object template_id;
	}
}