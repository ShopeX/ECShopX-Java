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
 * 仅 OpenAPI 文档；供应商商品起订量读写成功信封（读/写分支共用）。
 * 证据：{@code SupplierItemStartNumSettingRedisService}：
 * 读（:69-84）Redis SupplierItemStartNum:{companyId}：null/空白/非对象/解析异常 →
 * {supplier_item_start_num:true}（**缺省 true**）；命中对象 → convertValue 透传（不归一，
 * 写侧仅存布尔一键，遗留/外部写入可引入其余键）。
 * 写（:86-106）：归一后 {supplier_item_start_num:flag} 整键覆盖写并回显；
 * 序列化失败 → 422「保存供应商商品起订量设置失败」；Redis 读写异常未捕获 → 500。
 */
@Schema(name = "CompanysSupplierItemStartNumSettingSuccessEnvelope")
public class CompanysSupplierItemStartNumSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "起订量设置（读缺省/写回显，恒 1 键 supplier_item_start_num）")
	public CompanysSupplierItemStartNumSettingDataDoc data;

	@Schema(
			name = "CompanysSupplierItemStartNumSettingData",
			description = "读分支透传存储 Map（写侧仅 1 布尔键，遗留/外部写入可引入其余键）；"
					+ "写分支为归一后回显")
	public static class CompanysSupplierItemStartNumSettingDataDoc {

		@Schema(
				description = "供应商商品起订量开关（读缺省 true；写回显归一 flag；读透传不归一）",
				example = "true")
		public Boolean supplier_item_start_num;
	}
}