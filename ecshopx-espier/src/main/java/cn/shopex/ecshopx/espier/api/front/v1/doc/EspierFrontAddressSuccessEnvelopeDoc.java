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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 地址树成功信封（**非标准 ApiResult**：front AddressController.get 返回 Map.of("data",tree)，恒仅 data 一键，无 code/msg）。
 * 节点复用 admin EspierAddressNode（同源 EspierAddressTreeApplicationService.get：Redis address 缓存命中归一 / 未命中读 espier_address 回写；直辖县级展开）。
 * 类级 @FrontNoAuth 公开；副作用：缓存未命中时读 DB 写 Redis。
 */
@Schema(name = "EspierFrontAddressSuccessEnvelope", description = "地址树裸信封（仅 data 键，无 code/msg）")
public class EspierFrontAddressSuccessEnvelopeDoc {

	@io.swagger.v3.oas.annotations.media.ArraySchema(
			schema = @Schema(ref = "#/components/schemas/EspierAddressNode"),
			arraySchema = @Schema(description = "地址树（省级节点数组；children 递归市/区；节点 6 键见 EspierAddressNode）"))
	public java.util.List<Object> data;
}
