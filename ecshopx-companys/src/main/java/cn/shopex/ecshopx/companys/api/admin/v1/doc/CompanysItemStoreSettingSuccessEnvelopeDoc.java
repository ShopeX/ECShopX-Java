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
 * 仅 OpenAPI 文档；商品库存显示状态读写成功信封（GET/POST 同方法），对应
 * {@code ApiResult.ok(ItemStoreSettingRedisService.get/setItemStoreSetting(...))}：
 * data 恒 {item_store_status:布尔}；读路径归一（布尔原样/整数非 0/字符串 "1"/"true" 忽略大小写→true，
 * 其余字符串→false；null/缺键/其他节点类型/无值/非对象/异常→true）；写路径严格布尔。
 */
@Schema(name = "CompanysItemStoreSettingSuccessEnvelope")
public class CompanysItemStoreSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "库存显示开关（恒 {item_store_status} 布尔）")
	public CompanysItemStoreSettingDataDoc data;

	@Schema(name = "CompanysItemStoreSettingData")
	public static class CompanysItemStoreSettingDataDoc {

		@Schema(
				description = "库存显示开关（恒布尔；读路径：存储布尔原样、整数非 0→true、整数 0→false、"
						+ "字符串 trim 后 \"1\"/\"true\"（忽略大小写）→true、其余字符串（含 \"0\"/\"false\"）→false、"
						+ "null/缺键/其他节点类型（小数/数组/对象）→true、无值/空白/非对象/解析异常→true）",
				example = "true")
		public Boolean item_store_status;
	}
}