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
 * 仅 OpenAPI 文档；自营商品起订量读写成功信封（GET/POST 同方法），对应
 * {@code ApiResult.ok(ItemStartNumSettingRedisService.get/setItemStartNumSetting(...))}：
 * data 恒 {item_start_num}；读路径类型随存储（布尔/数值/字符串），缺省/异常 true；
 * 写路径恒布尔（!looselyEqualsFalseString）。
 */
@Schema(name = "CompanysItemStartNumSettingSuccessEnvelope")
public class CompanysItemStartNumSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "起订量开关（恒 {item_start_num} 一键）")
	public CompanysItemStartNumSettingDataDoc data;

	@Schema(name = "CompanysItemStartNumSettingData")
	public static class CompanysItemStartNumSettingDataDoc {

		@Schema(
				description = "自营商品起订量开关（读路径：存储布尔/数值/字符串**原样类型透传**，无值/非对象/缺键/null/"
						+ "其他类型/解析异常均 true；写路径恒布尔：值 loosely-equals \"false\"（布尔 true、字符串 \"false\"、"
						+ "LEGACY 模式下数值 0）时存 false，其余存 true）",
				example = "true")
		public Object item_start_num;
	}
}