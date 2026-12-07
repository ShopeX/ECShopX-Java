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

package cn.shopex.ecshopx.thirdparty.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；地图 Key 成功信封（**标准 ApiResult**，third-party front
 * MapController.get → MapFrontKeyService.get）。
 *
 * <p>**data 恒 3 键 {type, key, is_default}**（key 取自配置的 app_key）。
 * **无任何可用配置时三键均为 null**（不是空串、不是空对象）。
 *
 * <p>**type 入参只影响缓存键名**（third_party_map_{type}，TTL 60s），
 * **实际加载恒为高德 amap**：先取本公司 type=amap 中 **id 最大**的一行；
 * 无则取 is_default=true 的一行；再无则用服务端 amap 配置（app_key+app_secret 均非空时）
 * **新建一条默认 amap 记录**后返回；配置缺失 → 三键 null。
 *
 * <p>is_default 为 **0/1 整数**（非布尔）。
 *
 * <p>**副作用**：Redis 防击穿缓存读写（60s）；**无默认配置且服务端 amap 配置齐备时会 INSERT 一条 map_config**。
 */
@Schema(
		name = "ThirdPartyFrontMapKeySuccessEnvelope",
		description = "地图 Key 成功信封（标准 ApiResult；data 恒 3 键，无配置时全 null）")
public class ThirdPartyFrontMapKeySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "地图 Key 信息（恒 3 键）")
	public ThirdPartyFrontMapKeyDataDoc data;

	@Schema(name = "ThirdPartyFrontMapKeyData", description = "地图 Key 信息（3 键，无配置时全 null）")
	public static class ThirdPartyFrontMapKeyDataDoc {

		@Schema(description = "地图类型（**恒 amap**；无配置 → null）", example = "amap", nullable = true)
		public String type;

		@Schema(description = "地图 Key（配置 app_key；无配置 → null）", example = "0123456789abcdef", nullable = true)
		public String key;

		@Schema(
				description = "是否默认配置（**0/1 整数**；无配置 → null）",
				example = "1",
				nullable = true,
				allowableValues = {"0", "1"})
		public Integer is_default;
	}
}
