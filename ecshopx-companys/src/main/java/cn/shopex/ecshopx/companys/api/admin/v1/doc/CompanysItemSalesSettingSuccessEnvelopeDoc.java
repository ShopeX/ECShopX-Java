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
 * 仅 OpenAPI 文档；商品销量显示状态读写成功信封（GET/POST 同方法），对应
 * {@code ApiResult.ok(ItemSalesSettingRedisService.get/setItemSalesSetting(...))}：
 * data 恒 {item_sales_status:布尔}；读路径归一（布尔原样/整数非 0/字符串 "1"/"true" 忽略大小写→true，
 * 其余含 null/缺省/异常→true）；写路径严格布尔。
 */
@Schema(name = "CompanysItemSalesSettingSuccessEnvelope")
public class CompanysItemSalesSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "销量显示开关（恒 {item_sales_status} 布尔）")
	public CompanysItemSalesSettingDataDoc data;

	@Schema(name = "CompanysItemSalesSettingData")
	public static class CompanysItemSalesSettingDataDoc {

		@Schema(
				description = "销量显示开关（恒布尔；读路径：存储布尔原样、整数非 0、字符串 \"1\"/\"true\"（忽略大小写）→true，"
						+ "null/缺键/其他类型/无值/非对象/解析异常→true，\"0\"/\"false\"/整数 0→false）",
				example = "true")
		public Boolean item_sales_status;
	}
}