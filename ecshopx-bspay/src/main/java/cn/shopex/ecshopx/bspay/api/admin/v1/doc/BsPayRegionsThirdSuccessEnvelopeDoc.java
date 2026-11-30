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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；三级地区列表成功信封，对应运行时 {@code ApiResult.ok(List<Map>)}
 * （{@code BsPayRegionsListService.getRegionsThird}：省→市→区三层，市/省行含 children，区为叶子；
 * Redis bspay_regions_third 缓存命中原样返回，未命中查库回写）。节点复用 BsPayRegionNode（ref 树形）。
 */
@Schema(name = "BsPayRegionsThirdSuccessEnvelope")
public class BsPayRegionsThirdSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = BsPayRegionNodeDoc.class),
			arraySchema =
					@Schema(description = "省级地区数组（children 市 → children 区三层；区为叶子无 children）；无数据为 []"))
	public List<BsPayRegionNodeDoc> data;
}