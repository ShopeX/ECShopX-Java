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
 * 仅 OpenAPI 文档；保存域名配置成功信封，对应 {@code ApiResult.ok(SetDomainSettingData)}：
 * company_id 恒输出（字段级 ALWAYS）；pc_domain/h5_domain 仅本次传入对应键才输出
 * （类级 NON_NULL，未传键省略；传空串时输出 ""）。
 */
@Schema(name = "CompanysDomainSettingSaveSuccessEnvelope")
public class CompanysDomainSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（company_id 恒有；pc_domain/h5_domain 条件键：本次传入才出现）")
	public CompanysDomainSettingSaveDataDoc data;

	@Schema(name = "CompanysDomainSettingSaveData")
	public static class CompanysDomainSettingSaveDataDoc {

		@Schema(description = "公司 id（JWT 注入，恒输出）", example = "1")
		public Long company_id;

		@Schema(description = "已保存 PC 域名（条件键：本次传入 pc_domain 才出现；strip 后值，清空时为 \"\"）", example = "shop.example.com")
		public String pc_domain;

		@Schema(description = "已保存 H5 域名（条件键：本次传入 h5_domain 才出现；清空时为 \"\"）", example = "m.example.com")
		public String h5_domain;
	}
}