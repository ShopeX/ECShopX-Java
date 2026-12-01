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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取地址成功信封（**标准 ApiResult**，{@code ApiResult.ok(tree)}，
 * AddressController:51-52，返回类型 ApiResult&lt;List&lt;Map&gt;&gt;）。data 为地址树省级节点数组（每节点 6 键，children 递归）。
 * 证据：{@code EspierAddressTreeApplicationService.get}（:53-75）Redis 缓存命中 → normalizeAddressTree；未命中 → loadTreeFromDbAndWriteRedis（读 DB 写 Redis）。
 * 副作用：缓存未命中时读 espier_address 并写 Redis address 缓存。@Activated(routeAlias="espier.address.info")。
 */
@Schema(name = "EspierAddressSuccessEnvelope")
public class EspierAddressSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = EspierAddressNodeDoc.class),
			arraySchema = @Schema(description = "地址树（省级节点数组；children 递归市/区）"))
	public List<EspierAddressNodeDoc> data;
}